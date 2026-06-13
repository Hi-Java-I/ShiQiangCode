package com.drstrong.health.datasync.service.his.operation;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * p_sku 业务处理类
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:19
 */
@Slf4j
@Service
public class PatientModifyImpl implements ICanalDataOperation<Patient> {

	@Autowired
	private RedisTemplate<String, Object> redisTemplate;

	/**
	 * 要关注的表名,这里指要接收哪张表的 binlog
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	@Override
	public String operationTableName() {
		return "patient";
	}

	/**
	 * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	@Override
	public String businessUniqueType() {
		return BaseConstant.PATIENT_CHANGE_HANDLE;
	}

	/**
	 * 数据转换
	 *
	 * @param data 原始数据
	 * @return 转换后的数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public List<Patient> conver(List<?> data) {
		return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<Patient>>() {
		});
	}

	/**
	 * 执行插入操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doInsert(List<Patient> data) {
		if (CollectionUtil.isEmpty(data)) {
			log.error("需要操作的数据为空,不进行处理!");
			return;
		}
		Set<Long> ucPatientIds = data.stream().map(Patient::getUcUserId).collect(Collectors.toSet());
		log.info("{} 表的插入操作开始！ ucPatientIds={}, data={}", operationTableName(), ucPatientIds, data);
		ucPatientIds.forEach(ucPatientId -> redisTemplate.opsForSet().add(RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS, ucPatientId));
	}

	/**
	 * 执行更新操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doUpdate(List<Patient> data) {
		doInsert(data);
	}

	/**
	 * 执行删除操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doDelete(List<Patient> data) {
		log.info("{} 表的删除操作暂不处理！", operationTableName());
	}
}
