package com.drstrong.health.datasync.service.data;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.extra.validation.BeanValidationResult;
import cn.hutool.extra.validation.ValidationUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.constant.OrderDataCheckErrorMsg;
import com.drstrong.health.datasync.dao.mybatis.ehp.PatientMapper;
import com.drstrong.health.datasync.enums.OrderUserStrConvertEnum;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.DataRetryMqMessageDTO;
import com.drstrong.health.datasync.utils.QiWeiMessageUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2022/11/11 11:24
 */
@Slf4j
@Component
public class CanalDataOperationHandler<T> {
	public static ObjectMapper mapper;

	private static PatientMapper patientMapper;

	@Resource
	QiWeiMessageUtils qiWeiMessageUtils;

	@Value("${mall.order.weixin.flag:true}")
	private Boolean mallOrderWxFlag;

	static {
		mapper = new ObjectMapper();
		//在反序列化时忽略在 json 中存在但 Java 对象不存在的属性
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		//在序列化时日期格式默认为 yyyy-MM-dd'T'HH:mm:ss.SSSZ
		mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		//在序列化时忽略值为 null 的属性
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		// 驼峰转换
		mapper.setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE);
		// 时间格式处理
		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
		// 忽略 0 开头的数字串
		mapper.configure(JsonParser.Feature.ALLOW_NUMERIC_LEADING_ZEROS, true);
		JavaTimeModule javaTimeModule=new JavaTimeModule();
		//localDateTime按照 "yyyy-MM-dd HH:mm:ss"的格式进行序列化、反序列化
		javaTimeModule.addDeserializer(LocalDateTime.class,new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		javaTimeModule.addSerializer(LocalDateTime.class,new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		mapper.registerModule(javaTimeModule);
	}

	private final Map<String, ICanalDataOperation<T>> ENUM_OPERATE_MAP = Maps.newHashMapWithExpectedSize(8);

	@Autowired(required = false)
	List<ICanalDataOperation<T>> canalDataOperationList;

	@PostConstruct
	public void postConstruct() {
		if (CollectionUtil.isEmpty(canalDataOperationList)) {
			log.info("未找到任何canal数据处理类!!");
			return;
		}
		for (ICanalDataOperation<T> canalDataOperation : canalDataOperationList) {
			Assert.notBlank(canalDataOperation.operationTableName(), () -> new BusinessException(StrFormatter.format("该类 {} 未声明要处理的table名称,请检查代码!!", canalDataOperation.getClass())));
            ENUM_OPERATE_MAP.put(buildUniqueKey(canalDataOperation.operationTableName(), canalDataOperation.businessUniqueType()), canalDataOperation);
		}
	}

	/**
	 * 组装唯一键,表名+操作类型
	 */
	private String buildUniqueKey(String tableName, String operationType) {
		String name = StrUtil.nullToDefault(tableName, "");
		String type = StrUtil.nullToDefault(operationType, "");
		return name + "_" + type;
	}

	public void doMessage(CloudCanalMqBaseModel message) {
		try {
			// 1.基础参数校验
			if (Objects.equals(Boolean.FALSE, checkParam(message))) {
				return;
			}
			// 2.根据表名获取执行方法
            ICanalDataOperation<T> canalDataOperation = ENUM_OPERATE_MAP.get(buildUniqueKey(message.getTable(), message.getBusinessUniqueType()));
			List<T> data = canalDataOperation.conver(message.getData());
			// 3.根据消息类型进行调用
			String action = message.getAction().toUpperCase();
			switch (action) {
				case CloudCanalMqBaseModel.INSERT:
				case CloudCanalMqBaseModel.BOOTSTRAP_INSERT:
					canalDataOperation.doInsert(data);
					break;
				case CloudCanalMqBaseModel.UPDATE:
				case CloudCanalMqBaseModel.BOOTSTRAP_UPDATE:
					canalDataOperation.doUpdate(data);
					break;
				case CloudCanalMqBaseModel.DELETE:
				case CloudCanalMqBaseModel.BOOTSTRAP_DELETE:
					canalDataOperation.doDelete(data);
					break;
				default:
					log.warn("未找到对应的操作事件,不进行处理,当前的处理事件为:{}", action);
			}
		} catch (Exception e) {
			log.error("处理canal数据出现异常,参数为:{},异常信息为:", JSONUtil.toJsonStr(message), e);
			if (mallOrderWxFlag) {
				String errorMsg = StrFormatter.format("处理canal数据出现异常,请关注日志!!表名为:{},错误信息为:{}", message.getTable(), e.toString());
				qiWeiMessageUtils.sendMallOrderErrorMsg(errorMsg);
			}
			// TODO 暂时不放开
//			throw e;
		}
	}

	/**
	 * 执行消息重试
	 *
	 * @author liuqiuyi
	 * @date 2024/1/19 14:40
	 */
	public void doRetryMessage(DataRetryMqMessageDTO message) {
		// 1.基础参数校验
		if (Objects.equals(Boolean.FALSE, checkParam(message))) {
			return;
		}
		// 2.执行重试
		try {
			ICanalDataOperation<T> canalDataOperation = ENUM_OPERATE_MAP.get(buildUniqueKey(message.getTableName(), message.getBusinessUniqueType()));
			canalDataOperation.doRetry(message);
		} catch (Exception e) {
			log.error("处理消息重试出现异常,参数为:{},异常信息为:{}", JSONUtil.toJsonStr(message), e);
			if (mallOrderWxFlag) {
				String errorMsg = StrFormatter.format("处理消息重试出现异常,请关注日志!!表名为:{},错误信息为:{}", message.getTableName(), e.toString());
				qiWeiMessageUtils.sendMallOrderErrorMsg(errorMsg);
			}
			throw e;
		}
	}

	/**
	 * 接收参数校验
	 *
	 * @author liuqiuyi
	 * @date 2022/10/27 14:38
	 */
	private boolean checkParam(DataRetryMqMessageDTO message) {
		if (Objects.isNull(message)) {
			log.error("接收到的重试数据为空!!");
			return false;
		}
		log.info("接收到重试的消息,内容为:{}", JSONUtil.toJsonStr(message));
		// 1.校验基本入参
		BeanValidationResult beanValidationResult = ValidationUtil.warpValidate(message);
		if (!beanValidationResult.isSuccess()) {
			String errorMessage = beanValidationResult.getErrorMessages().stream().map(BeanValidationResult.ErrorMessage::getMessage).collect(Collectors.joining(","));
			log.error("接收到的cancel消息必填校验未通过!异常信息为:{}", errorMessage);
			return false;
		}
		// 2.校验是否有处理类
		if (!ENUM_OPERATE_MAP.containsKey(buildUniqueKey(message.getTableName(), message.getBusinessUniqueType()))) {
			log.error("{} 表未找到任何处理类,不进行数据处理,业务类型为:{} !", message.getTableName(), message.getBusinessUniqueType());
			return false;
		}
		// 3.校验是否有数据需要处理
		if (StrUtil.isBlank(message.getUniqueKey())) {
			log.error("需要重试的数据为空,不进行处理!");
			return false;
		}
		return true;
	}

	/**
	 * 接收参数校验
	 *
	 * @author liuqiuyi
	 * @date 2022/10/27 14:38
	 */
	private boolean checkParam(CloudCanalMqBaseModel message) {
		if (Objects.isNull(message)) {
			log.error("接受到canal的数据为空!!");
			return false;
		}
		log.info("trade_id为：{}，接收到的cancel消息为:{}", message.getUniqueId(), JSONUtil.toJsonStr(message));
		// 1.校验基本入参
		BeanValidationResult beanValidationResult = ValidationUtil.warpValidate(message);
		if (!beanValidationResult.isSuccess()) {
			String errorMessage = beanValidationResult.getErrorMessages().stream().map(BeanValidationResult.ErrorMessage::getMessage).collect(Collectors.joining(","));
			log.error("接收到的cancel消息必填校验未通过!异常信息为:{}", errorMessage);
			return false;
		}
		// 2.校验是否有处理类
		if (!ENUM_OPERATE_MAP.containsKey(buildUniqueKey(message.getTable(), message.getBusinessUniqueType()))) {
			log.error("{} 表未找到任何处理类,不进行数据处理,业务类型为:{} !", message.getTable(), message.getBusinessUniqueType());
			return false;
		}
		// 3.校验是否有数据需要处理
		if (CollectionUtil.isEmpty(message.getData())) {
			log.error("需要操作的数据为空,不进行处理!");
			return false;
		}
		return true;
	}

	/**
	 * 转换用户 id
	 *
	 * @author liuqiuyi
	 * @date 2022/11/11 16:17
	 */
	public static Long converUserId(Object userId) {
		if (Objects.isNull(userId)) {
			return 0L;
		}
		try {
			if (userId instanceof String) {
				String userName = ((String) userId).trim();
				if (StrUtil.equals(CharSequenceUtil.EMPTY, userName) || StrUtil.equals(OrderDataCheckErrorMsg.ZERO, userName)) {
					return 0L;
				}
				// 先找是不是默认的
				Long idByName = OrderUserStrConvertEnum.getIdByName(userName);
				if (ObjectUtil.notEqual(idByName, 0L)) {
					return idByName;
				}
				// 获取 Mapper 类
				if (ObjectUtil.isNull(patientMapper)) {
					PatientMapper patientMapper = SpringUtil.getBean(PatientMapper.class);
					if (ObjectUtil.isNull(patientMapper)) {
						return 0L;
					}
					CanalDataOperationHandler.patientMapper = patientMapper;
				}
				// 最后从患者表中获取一下,找不到就是 0L
				LambdaQueryWrapper<Patient> queryWrapper = new LambdaQueryWrapper<Patient>().eq(Patient::getName, userName);
				List<Patient> patients = patientMapper.selectList(queryWrapper);
				if (CollectionUtil.isEmpty(patients)) {
					return 0L;
				}
				return patients.get(0).getUcUserId();
			} else if (userId instanceof Long) {
				return (Long) userId;
			} else if (userId instanceof Integer) {
				return ((Integer) userId).longValue();
			}
		} catch (Exception e) {
			log.info("用户id转换为整数类型出错,将默认设置为0,错误的id是:{}", userId);
		}
		return 0L;
	}

	/**
	 * 设置默认时间
	 *
	 * @author liuqiuyi
	 * @date 2022/11/15 16:44
	 */
	public static void defaultSetStartTime(OrderDataCheckRequest orderDataCheckRequest) {
		if (ObjectUtil.isNotNull(orderDataCheckRequest) && ObjectUtil.isNull(orderDataCheckRequest.getStartTime()) && ObjectUtil.isNull(orderDataCheckRequest.getEndTime())) {
			LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusDays(15L));
			orderDataCheckRequest.setStartTime(startTime);
		}
	}

	/**
	 * 校验操作类是否存在
	 *
	 * @author liuqiuyi
	 * @date 2022/11/16 10:16
	 */
	public void checkOperationIsExist(String oldTableName) {
		if (!ENUM_OPERATE_MAP.containsKey(oldTableName)) {
			throw new BusinessException("根据传参未找到任何处理类,不进行数据校验处理!");
		}
	}

	/**
	 * maxwell 投递的 kafka 消息非空校验
	 *
	 * @author liuqiuyi
	 * @date 2023/1/18 15:39
	 */
	public String maxwellKafkaMessageDataCheck(ConsumerRecord<?, ?> record) {
		// 入参判断
		if (Objects.isNull(record)) {
			log.error("kafka接收到的record为null");
			return null;
		}
		String message = Optional.ofNullable(record.value()).map(Object::toString).orElse(null);
		if (StringUtils.isBlank(message)) {
			log.error("kafka接收到的value为null,传入的参数为:{}", JSONUtil.toJsonStr(record));
			return null;
		}
		return message;
	}
}
