package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.dao.RequireFollowRecordDao;
import com.drstrong.health.assistant.entity.RequireFollowRecord;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.enums.CreatorTypeEnum;
import com.drstrong.health.assistant.enums.RequireFollowHitSceneEnum;
import com.drstrong.health.assistant.enums.RequireFollowSendStatusEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.EventTraceFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.dto.RequireFollowHitSceneDTO;
import com.drstrong.health.assistant.model.dto.RequireFollowListDTO;
import com.drstrong.health.assistant.model.dto.RequireFollowPatientDoctorDTO;
import com.drstrong.health.assistant.model.request.requireFollow.RequireFollowSubmitRecordRequest;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowEnumListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowListVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowNavigationVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowResponseListVO;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.SystemAlarmProducer;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.assistant.service.IRequireFollowWorkService;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.PatientGuideTraceEventTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.RequireFollowSendMessageMqMsg;
import com.drstrong.health.common.mq.RequireFollowSendPartitionMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName RequireFollowServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:46
 */
@Service
@Slf4j
public class RequireFollowServiceImpl extends ServiceImpl<RequireFollowRecordDao, RequireFollowRecord> implements IRequireFollowWorkService {
    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private EmrRemotePlus emrRemotePlus;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Autowired
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Autowired
    private DoctorFeignPlus doctorFeignPlus;

    @Autowired
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private RequireFollowRecordDao requireFollowRecordDao;


    @Value(value = "${require.follow.workorder.result.types}")
    private String workOrdersResultTypes;

    @Value("${doctor.assistant.pre.generate.require.key.minute:5}")
    private Integer preGeneratedRequireTime;

    @Value("${doctor.assistant.create.generate.require.key.minute:5}")
    private Integer createGeneratedRequireTime;

    @Value("${doctor.assistant.require.follow.record.parentRecordId.maxLength:2550}")
    private Long maxParentRecordIdLength;

    @Value("${doctor.assistant.pre.generate.require.record.days:14}")
    private Integer preGeneratedRequireRecordDays;

    @Value("${doctor.assistant.pre.generate.require.record.hours:8}")
    private Integer preGeneratedRequireRecordHours;

    @Value("${doctor.assistant.pre.generate.require.record.insert:true}")
    private Boolean preGeneratedRequireRecordInsert;

    @Value("${doctor.assistant.create.generate.require.send.seconds:60}")
    private Integer createGenerateSendSeconds;

    @Value("${doctor.assistant.create.generate.require.limit.minutes.size:500}")
    private Integer createGenerateLimitSize;

    @Value("${rocketmq.doctor.assistant.require.follow.send.msg.topic}")
    private String requireMsgSendTopic;

    @Value("${doctor.assistant.require.follow.submit.have.cure.msg:当前已存在待就诊或待确认的预约单}")
    private String submitHaveCureMsg;

    /**
     * @param ucPatientId
     * @param ucDoctorId
     * @param workOrderId
     * @return com.drstrong.health.common.model.Result<java.util.List < com.drstrong.health.assistant.model.response.requireFollow.RequireFollowListVO>>
     * @Description 进度跟踪列表
     * @Date 2024/11/14
     * patientGuide——bindDoctor	绑定医生event_user记录患者
     * consult——consultStart		发起问诊event_user记录患者
     * consult——consultAccept		接受问诊event_user记录患者
     * prescription——prescriptionDoctorNew	开方event_user记录患者
     * prescription——prescriptionPatientBuy	购买处方event_user记录患者
     *
     *
     **/
    @Override
    public List<RequireFollowListVO> pendingWorkOrderList(Long ucPatientId, Long ucDoctorId, Long workOrderId) {
        try {
            // 验证工单是否有效
            WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
            if (workOrderInfo == null || workOrderInfo.getDealTime() == null || isDefaultDealTime(workOrderInfo.getDealTime())) {
                return new ArrayList<>();
            }
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderInfo.getExtraInfo());
            if (Objects.isNull(extraInfoDTO) || Objects.isNull(extraInfoDTO.getFirstDealTime()) || isDefaultDealTime(extraInfoDTO.getFirstDealTime())) {
                return new ArrayList<>();
            }

            // 查询埋点记录
            List<BusinessEventRecordResponse> eventRecords = getBusinessEventRecords(ucPatientId, ucDoctorId, extraInfoDTO.getFirstDealTime());
            if (CollectionUtils.isEmpty(eventRecords)) {
                return new ArrayList<>();
            }

            // 解析事件记录为需求跟踪列表,过滤事件不属于该患者的数据
            List<RequireFollowListVO> followList = eventRecords.stream()
                    .map(record -> {
                        try {
                            RequireFollowListVO follow = parseEventToFollowListVO(record);
                            // 过滤掉ucPatientId不等于传入参数的记录
                            return (Objects.isNull(follow.getUcPatientId()) || !follow.getUcPatientId().equals(ucPatientId)) ? null : follow;
                        } catch (JsonProcessingException e) {
                            log.error("Error parsing event content", e);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // 获取患者信息
            String patientName = getPatientName(ucPatientId);
            if (patientName == null) {
                return new ArrayList<>();
            }

            // 获取所有需要的医生信息
            Map<Long, DoctorVO> doctorMap = new HashMap<>();
            List<Long> doctorIds = followList.stream()
                    .filter(vo -> vo.getUcDoctorId() != null)
                    .map(RequireFollowListVO::getUcDoctorId)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(doctorIds)) {
                doctorMap = getDoctorsInfo(doctorIds);
            }

            // 获取所有医助信息
            Map<Long, DaDoctorAssistantVO> daDoctorMap = new HashMap<>();
            List<Long> daDoctorIds = followList.stream()
                    .filter(vo -> vo.getDoctorAssistantId() != null)
                    .map(RequireFollowListVO::getDoctorAssistantId)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(daDoctorIds)) {
                daDoctorMap = getDaDoctorAssistantInfo(daDoctorIds);
            }

            // 更新每个需求跟踪项的标题
            updateTitles(followList, patientName, doctorMap, daDoctorMap);

            return followList;
        } catch (Exception e) {
            log.error("查询需求跟踪进度列表失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * @param businessType
     * @return java.util.List<com.drstrong.health.assistant.model.response.requireFollow.RequireFollowEnumListVO>
     * <p>
     * 1-成功绑定医生,2-多次触达未联系上,3-患者不要绑定;51-达成服务目的,52-需持续触达,53-未触达到用户,54-要求不触达,55-择期触达,101-其他
     * @Description 跟踪结果枚举列表
     * @Date 2024/11/14
     **/
    @Override
    public List<RequireFollowEnumListVO> followResultEnumList(Long businessType) {
        // 将配置项按分号分割，得到每个工单类型的配置
        Map<Integer, Map<Integer, String>> workOrderResultMap = parseWorkOrderResultTypes(workOrdersResultTypes);

        // 根据工单类型获取对应的结果类型Map
        Map<Integer, String> resultTypesMap = workOrderResultMap.getOrDefault(businessType.intValue(), Collections.emptyMap());

        // 转换为List<RequireFollowEnumListVO>
        return resultTypesMap.entrySet().stream()
                .map(entry -> new RequireFollowEnumListVO(entry.getKey().longValue(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * @param request
     * @Description 提交需求跟踪结果
     * @Date 2024/11/15
     **/
    @Override
    public Result<Void> submitFollowRecord(RequireFollowSubmitRecordRequest request) {
        try {
            if (Objects.isNull(request)) {
                return Result.failed("参数不合法");
            }
            //如果医生存在，查询是否存在待确认、待就诊的预约单
            if (!Objects.equals(request.getUcDoctorId(), YesNoEnum.NO.getValue().longValue())) {
                // 是否存在待确认、待就诊的预约单  存在则true
                CureReserveOrderNewRequest cureReserveOrderNewRequest = new CureReserveOrderNewRequest()
                        .setUcDoctorId(request.getUcDoctorId()).setUcPatientId(request.getUcPatientId())
                        .setReserveStateList(Arrays.asList(CureReserveConstant.RESERVE_STATE_TO_CONSULT, CureReserveConstant.RESERVE_STATE_PATIENT))
                        .setPage(CureReserveOrderNewRequest.DEFAULT_PAGE).setPageSize(CureReserveOrderNewRequest.DEFAULT_PAGE);

                PageResult<CureReserveInfoResponse> result = cureFeignPlus.reserveList(cureReserveOrderNewRequest);
                if (result != null && result.getTotalCount() > 0) {
                    return Result.failed(submitHaveCureMsg);
                }
            }


            //查询是否已经存在数据，若存在设置为取消推送
            List<RequireFollowHitSceneDTO> requireFollowRecords = new ArrayList<>();
            RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
            sceneDTO.setUcPatientId(request.getUcPatientId());
            sceneDTO.setUcDoctorId(request.getUcDoctorId());
            requireFollowRecords.add(sceneDTO);
            List<RequireFollowRecord> updateRequireList = updateRequireFollowToUnSend(requireFollowRecords, null);

            //新增新的数据
            Integer role = UserUtil.getRole();
            Long ucUserId = UserUtil.getUserId();
            request.setRole(role);
            request.setUcUserId(ucUserId);
            daInsertRequireFollowRecord(request, updateRequireList);
        } catch (Exception e) {
            log.error("提交需求跟踪结果request：{} ", request, e);
        }
        return Result.success();
    }

    /**
     * @param yesterday
     * @param ucPatientIds
     * @Description 需求跟踪工单预生产，执行前一天的操作
     * @Date 2024/11/15
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void preGeneratedRequireFollow(LocalDateTime yesterday, List<Long> ucPatientIds) {
        String redisKey = RedisKeyGenerator.getPreGeneratedRequireFollowLockKey(yesterday.toString());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "preGeneratedRequireFollow", preGeneratedRequireTime, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("需求跟踪工单预生产正在处理中:{}", yesterday);
            return;
        }
        try {
            // 1.统一方法
            List<RequireFollowHitSceneDTO> requireFollowRecords = buildRequireFollowList(yesterday);
            if (CollectionUtils.isEmpty(requireFollowRecords)) {
                log.info("需求跟踪工单预生产，没有需要预生成的数据：{}", yesterday);
                return;
            }
            // 2.查询需求跟踪表中是否存在预生成数据，存在则老数据更新为取消推送
            List<RequireFollowRecord> updateRequireList = updateRequireFollowToUnSend(requireFollowRecords, ucPatientIds);
            // 3.新增预生成数据（预生成根据传入医生进行限制）
            insertRequireFollowRecord(requireFollowRecords, updateRequireList, ucPatientIds);
        } catch (Exception e) {
            log.error("需求跟踪工单预生产，执行前一天的操作定时任务失败yesterday：{} ucDoctorIds:{}", yesterday, ucPatientIds,e);
            systemAlarmProducer.sendSystemAlarm("需求跟踪工单预生产，执行前一天的操作" + yesterday + "定时任务失败", "", e.toString(), 0);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    /**
     * @param yesterday
     * @param ucPatientIds
     * @Description 预约单生成，取消推送需求跟踪数据定时任务，执行前一天数据
     * @Date 2024/11/15
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRequireFollowByCureReserve(LocalDateTime yesterday, List<Long> ucPatientIds) {
        try {
            log.info("预约单生成，取消推送需求跟踪数据定时任务开始日期：{} ucPatientIds:{}", yesterday, ucPatientIds);
            // 根据日期查询今日创建的预约单，如果有ucDoctorIds，只限制这几个医生的需求跟踪数据删除
            List<CureReserveInfoResponse> yesterdayCureReserveList = cureFeignPlus.getCureReserveListByCreateAndUcPatientId(yesterday, ucPatientIds);
            if (CollectionUtils.isEmpty(yesterdayCureReserveList)) {
                return;
            }
            log.info("远程调用cure服务根据创建日期和医生列表获取预约单信息结果：{} cureIds：{}", yesterday, yesterdayCureReserveList.stream().map(CureReserveInfoResponse::getReserveId).distinct().collect(Collectors.toList()));

            // 批量查询对应的需求跟踪数据
            List<RequireFollowRecord> requireFollowRecords = buildRequireFollowRecordList(yesterdayCureReserveList);
            log.info("预约单生成，批量查询对应的需求跟踪数据requireFollowRecords：{} ", requireFollowRecords);
            if (CollectionUtils.isEmpty(requireFollowRecords)) {
                return;
            }

            // 批量更新需求跟踪结果记录表，将所有未推送的置为取消推送
            updateCancelRequireFollowRecord(yesterdayCureReserveList, requireFollowRecords);
        } catch (Exception e) {
            log.error("预约单生成，取消推送需求跟踪数据定时任务失败now：{} ucPatientIds:{}", yesterday, ucPatientIds);
            systemAlarmProducer.sendSystemAlarm("预约单生成，取消推送需求跟踪数据" + yesterday + "定时任务失败", "", e.toString(), 0);
        }
    }

    /**
     * @param localDateTime
     * @param ucPatientIds
     * @Description 实际生成需求跟踪后续操作
     * @Date 2024/11/15
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createGeneratedRequireFollow(LocalDateTime localDateTime, List<Long> ucPatientIds) {
        String redisKey = RedisKeyGenerator.getCreateGeneratedRequireFollowLockKey(localDateTime.toString());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "createGeneratedRequireFollow", createGeneratedRequireTime, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("需求跟踪工单实际生成正在处理中:{}", localDateTime.toString());
            return;
        }
        try {
            //组装发送集合
            List<RequireFollowSendMessageMqMsg> sendMsgList = buildSendMsgList(localDateTime, ucPatientIds);
            if (CollectionUtil.isEmpty(sendMsgList)) {
                return;
            }
            // 进行分组发放
            sendRequireFollowMsg(sendMsgList);
        } catch (Exception e) {
            log.error("实际生成需求跟踪后续操作定时任务失败now：{} ucPatientIds:{}", localDateTime, ucPatientIds);
            systemAlarmProducer.sendSystemAlarm("实际生成需求跟踪后续操作" + localDateTime + "定时任务失败", "", e.toString(), 0);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    private List<RequireFollowSendMessageMqMsg> buildSendMsgList(LocalDateTime localDateTime, List<Long> ucPatientIds) {
        // 1.根据日期查询需要推送的需求跟踪
        List<RequireFollowRecord> sendRecordList = getWaitPushRequireFollowByDate(localDateTime);
        if (CollectionUtils.isEmpty(sendRecordList)) {
            log.info("实际生成需求跟踪无需要推送的话术：{}", localDateTime);
            return null;
        }
        // 2.查询期间是否有过新的命中情况
        List<RequireFollowHitSceneDTO> hitSceneDTOList = sceneRequireFollowForUcPatientIdAndUcDoctorId(sendRecordList);
        if (CollectionUtils.isEmpty(hitSceneDTOList)) {
            log.info("实际生成需求跟踪预生成和当前情况对比都未能命中：{}", sendRecordList);
            if (CollectionUtil.isNotEmpty(ucPatientIds)) {
                return null;
            }
            //没有命中或全部存在预约单，全部更新为取消推送
            List<Long> unPushedList = sendRecordList.stream().map(RequireFollowRecord::getId).distinct().collect(Collectors.toList());
            updateRequireFollowUnPushed(unPushedList);
            return null;
        }
        // 3.获取命中列表
        List<RequireFollowSendMessageMqMsg> sendMsgList = sendCreateRequireFollowRecord(sendRecordList, hitSceneDTOList, localDateTime);
        if (CollectionUtils.isEmpty(sendMsgList)) {
            log.info("实际生成需求跟踪命中需要发放的数据不存在：{}", sendMsgList);
            return null;
        }
        // 为测试验证使用
        if (CollectionUtils.isNotEmpty(ucPatientIds)) {
            sendMsgList.removeIf(msg -> !ucPatientIds.contains(msg.getUcPatientId()));
            return sendMsgList;
        }
        // 4.将发放时的命中情况进行收集
        List<RequireFollowRecord> updateRequireList = updateCreatePushHitBuildList(sendRecordList, hitSceneDTOList, localDateTime);
        if (CollectionUtils.isNotEmpty(updateRequireList)){
            //更新实际的命中情况，不影响发放逻辑
            this.updateBatchById(updateRequireList);
        }
        // 5.未命中的全部更新为取消推送
        unPushedRequireFollowList(sendRecordList, sendMsgList);
        return sendMsgList;
    }

    @Override
    public List<RequireFollowResponseListVO> selectRequireFollowList(RequireFollowListDTO requireFollowListDTO) {
        if (Objects.isNull(requireFollowListDTO)) {
            return new ArrayList<>();
        }
        List<RequireFollowRecord> records = this.list(Wrappers.<RequireFollowRecord>lambdaQuery()
                .eq(Objects.nonNull(requireFollowListDTO.getId()), RequireFollowRecord::getId, requireFollowListDTO.getId())
                .in(CollectionUtils.isNotEmpty(requireFollowListDTO.getIdList()), RequireFollowRecord::getId, requireFollowListDTO.getIdList())
                .eq(Objects.nonNull(requireFollowListDTO.getUcPatientId()), RequireFollowRecord::getUcPatientId, requireFollowListDTO.getUcPatientId())
                .eq(Objects.nonNull(requireFollowListDTO.getUcDoctorId()), RequireFollowRecord::getUcDoctorId, requireFollowListDTO.getUcDoctorId())
                .eq(Objects.nonNull(requireFollowListDTO.getRecordSendStatus()), RequireFollowRecord::getRecordSendStatus, requireFollowListDTO.getRecordSendStatus())
                .in(CollectionUtils.isNotEmpty(requireFollowListDTO.getRecordSendStatusList()), RequireFollowRecord::getRecordSendStatus, requireFollowListDTO.getRecordSendStatusList())
                .eq(Objects.nonNull(requireFollowListDTO.getRecordHitScene()), RequireFollowRecord::getRecordHitScene, requireFollowListDTO.getRecordHitScene())
                .eq(Objects.nonNull(requireFollowListDTO.getBusinessWorkOrderId()), RequireFollowRecord::getBusinessWorkOrderId, requireFollowListDTO.getBusinessWorkOrderId())
                .eq(Objects.nonNull(requireFollowListDTO.getPrivateChatWorkOrderId()), RequireFollowRecord::getPrivateChatWorkOrderId, requireFollowListDTO.getPrivateChatWorkOrderId())
                .in(CollectionUtils.isNotEmpty(requireFollowListDTO.getPrivateChatWorkOrderIds()), RequireFollowRecord::getPrivateChatWorkOrderId, requireFollowListDTO.getPrivateChatWorkOrderIds())
                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
                .orderByDesc(RequireFollowRecord::getId)
        );
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        return BeanUtil.copyToList(records, RequireFollowResponseListVO.class);
    }

    @Override
    public void requireFollowSendMsgCallback(String businessJSON, String msgId) {
        //回调后，更新需求跟踪表
        RequireFollowResponseListVO requireFollow = JSONObject.parseObject(businessJSON, RequireFollowResponseListVO.class);
        this.update(Wrappers.<RequireFollowRecord>lambdaUpdate().eq(RequireFollowRecord::getId, requireFollow.getId())
                .set(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.IS_PUSHED.getValue())
                .set(RequireFollowRecord::getPushBusinessId, msgId)
                .set(RequireFollowRecord::getPushBusinessTime, new Date()));
    }

    @Override
    public void updateRequireFollowRecord(RequireFollowRecord followRecord) {
        requireFollowRecordDao.updateByPrimaryKeySelective(followRecord);
    }

    @Override
    public Boolean getPatientDiseaseForRequire(Long ucPatientId, Long ucDoctorId, Long workOrderId) {
        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcPatientId(ucPatientId);
        patientDiseaseRequest.setUcDoctorId(ucDoctorId);
        patientDiseaseRequest.setRequireFollowWorkOrderId(workOrderId);
        List<PatientDiseaseDTO> patientDiseaseDTOS = emrRemotePlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest);
        if (CollectionUtils.isEmpty(patientDiseaseDTOS)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 跟踪结果枚举列表，根据配置划分返回值
     */
    private Map<Integer, Map<Integer, String>> parseWorkOrderResultTypes(String workOrdersResultTypes) {
        // 将所有的工单配置字符串按分号分割
        String[] workOrderEntries = workOrdersResultTypes.split(";");
        Map<Integer, Map<Integer, String>> resultMap = new HashMap<>();

        for (String entry : workOrderEntries) {
            String[] parts = entry.split(":");
            if (parts.length == 2) {
                int workOrderType = Integer.parseInt(parts[0]);
                Map<Integer, String> resultTypesMap = new HashMap<>();

                // 将结果类型按逗号分割
                String[] resultTypes = parts[1].split(",");
                for (String resultType : resultTypes) {
                    String[] resultParts = resultType.split("-");
                    if (resultParts.length == 2) {
                        int resultValue = Integer.parseInt(resultParts[0]);
                        String resultName = resultParts[1];
                        resultTypesMap.put(resultValue, resultName);
                    }
                }
                resultMap.put(workOrderType, resultTypesMap);
            }
        }
        return resultMap;
    }

    /**
     * 根据预约单批量查询对应的需求跟踪数据
     */
    private List<RequireFollowRecord> buildRequireFollowRecordList(List<CureReserveInfoResponse> yesterdayCureReserveList) {
        // 1.过滤患者数据，查询需求跟踪为患者未绑定医生，存在患者ucId，医生ucId为0
        List<Long> ucPatientIdList = yesterdayCureReserveList.stream()
                .map(CureReserveInfoResponse::getUcPatientId)
                .distinct()
                .collect(Collectors.toList());

        List<RequireFollowRecord> patientList = this.list(Wrappers.<RequireFollowRecord>lambdaQuery()
                .in(RequireFollowRecord::getUcPatientId, ucPatientIdList)
                .eq(RequireFollowRecord::getUcDoctorId, YesNoEnum.NO.getValue())
                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue())
                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
        );

        // 2. 从 yesterdayCureReserveList 获取患者和医生数据，存入 RequireFollowPatientDoctorDTO
        List<RequireFollowPatientDoctorDTO> patientDoctorPairs = yesterdayCureReserveList.stream()
                .map(reserveInfo -> {
                    RequireFollowPatientDoctorDTO dto = new RequireFollowPatientDoctorDTO();
                    dto.setUcDoctorId(reserveInfo.getUcDoctorId());
                    dto.setUcPatientId(reserveInfo.getUcPatientId());
                    return dto;
                })
                .distinct() // 去重，避免重复的患者和医生对
                .collect(Collectors.toList());

        // 3. 添加一对一匹配的查询条件
        LambdaQueryWrapper<RequireFollowRecord> queryWrapper = Wrappers.lambdaQuery();
        // 使用 RequireFollowPatientDoctorDTO 构建一对一的查询条件
        for (RequireFollowPatientDoctorDTO pair : patientDoctorPairs) {
            // 忽略未绑定医生的患者
            if (pair.getUcDoctorId() != null && pair.getUcDoctorId() > 0) {
                queryWrapper.or(wrapper ->
                        wrapper.eq(RequireFollowRecord::getUcPatientId, pair.getUcPatientId())
                                .eq(RequireFollowRecord::getUcDoctorId, pair.getUcDoctorId())
                                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue())
                                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
                );
            }
        }


        // 查询符合一对一匹配条件的记录
        List<RequireFollowRecord> patientDoctorList = this.list(queryWrapper);

        // 4. 数据整合：将未绑定医生的患者记录与一对一匹配的记录合并
        List<RequireFollowRecord> returnList = new ArrayList<>();
        returnList.addAll(patientList);
        returnList.addAll(patientDoctorList);

        // 5. 返回结果
        return returnList;
    }

    /**
     * 批量更新需求跟踪结果数据
     */
    private void updateCancelRequireFollowRecord(List<CureReserveInfoResponse> yesterdayCureReserveList, List<RequireFollowRecord> requireFollowRecords) {
        // 1.根据医患拆分为key
        Map<String, Long> combinedMap = buildCureReserveInfoMaps(yesterdayCureReserveList);

        // 2.循环匹配，设置为取消推送
        List<RequireFollowRecord> updateList = new ArrayList<>();
        for (RequireFollowRecord followRecord : requireFollowRecords) {
            String key = followRecord.getUcPatientId() + "," + followRecord.getUcDoctorId();
            if (Objects.nonNull(combinedMap.get(key))) {
                followRecord.setCureReserveId(combinedMap.get(key));
                followRecord.setRecordSendStatus(RequireFollowSendStatusEnum.UN_PUSHED.getValue());
                followRecord.setChangedAt(new Date());
                updateList.add(followRecord);
            }
        }

        // 3.更新数据库
        if (CollectionUtils.isNotEmpty(updateList)) {
            log.info("预约单生成，批量更新对应的需求跟踪数据updateList：{} ", updateList);
            this.updateBatchById(updateList);
        }
    }

    /**
     * 根据医患构造成map类型，key分为两种
     */
    private Map<String, Long> buildCureReserveInfoMaps(List<CureReserveInfoResponse> yesterdayCureReserveList) {
        // 1. 创建第一个 Map：key 为 "ucPatientId,ucDoctorId"，value 为 CureReserveInfoResponse 的 id。重复保留第一个
        Map<String, Long> patientDoctorMap = yesterdayCureReserveList.stream()
                .collect(Collectors.toMap(
                        response -> response.getUcPatientId() + "," + response.getUcDoctorId(),
                        CureReserveInfoResponse::getReserveId,
                        (existing, replacement) -> existing
                ));

        // 2. 创建第二个 Map：key 为 "ucPatientId,0"，value 为 CureReserveInfoResponse 的 id。重复保留第一个
        Map<String, Long> patientOnlyMap = yesterdayCureReserveList.stream()
                .collect(Collectors.toMap(
                        response -> response.getUcPatientId() + ",0",
                        CureReserveInfoResponse::getReserveId,
                        (existing, replacement) -> existing
                ));

        // 合并两个 Map
        Map<String, Long> combinedMap = new HashMap<>();
        combinedMap.putAll(patientDoctorMap);
        combinedMap.putAll(patientOnlyMap);
        return combinedMap;
    }

    /**
     * 统一方法，根据患者ucId，查询需求跟踪的命中情况
     */
    private List<RequireFollowHitSceneDTO> buildRequireFollowList(LocalDateTime createTime) {
        List<RequireFollowHitSceneDTO> returnList = new ArrayList<>();
        //1.查询患者注册未绑定医生
        getPatientNoBindDoctor(createTime, returnList);
        //2.查询患者已绑定医生未发起问诊
        getPatientBindNoConsult(createTime, returnList);
        //3.查询患者问诊未开方
        getConsultUnRecommend(createTime, returnList);
        //4.查询是否开方设置无需复诊
        getRecommendSetNoCure(createTime, returnList);
        //5.查询是否补充诊疗记录设置无需复诊
        getSupplementSetCancelCure(createTime, returnList);
        //6.查询单开健康辅助方无复诊日
        getOnlyHealthSetNoCure(createTime, returnList);
        // 数据为空直接返回
        if (CollectionUtils.isEmpty(returnList)) {
            return returnList;
        }
        // 过滤患者为0的情况
        List<RequireFollowHitSceneDTO> filteredList = returnList.stream()
                .filter(dto -> dto.getUcPatientId() != null && dto.getUcPatientId() != 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filteredList)){
            log.info("需求跟踪预生成所有数据都是患者错误数据returnList：{}",returnList);
            return new ArrayList<>();
        }
        //6.数据整理，过滤医生+患者信息相同的数据，按时间顺序拿取时间最大的一条
        // 查询今天健管创建的，根据两个ucPatientId和ucDoctorId为key，
        // 比较如果requireFollowHitSceneDTOS的recordHitSceneTime小于等于daCreateList的createdAt，requireFollowHitSceneDTOS移除
        return buildRequireFollowHitSceneDtoList(filteredList, createTime);
    }

    private void getOnlyHealthSetNoCure(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<HealthPrescirptUnCureDTO> healthPrescirptUnCureList = recomFeignPlus.selectOnlyHealthSetCancelCure(createTime);
        if (CollectionUtils.isNotEmpty(healthPrescirptUnCureList)) {
            for (HealthPrescirptUnCureDTO healthPrescirptUnCure : healthPrescirptUnCureList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(healthPrescirptUnCure.getUcPatientId());
                sceneDTO.setUcDoctorId(healthPrescirptUnCure.getUcDoctorId());
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.SINGLE_HEALTH_RECOMMEND_SET_UN_CURE.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.SINGLE_HEALTH_RECOMMEND_SET_UN_CURE.getDescription());
                sceneDTO.setRecordHitSceneTime(healthPrescirptUnCure.getCreatedAt());
                sceneDTO.setRecordHitBusinessId(healthPrescirptUnCure.getId().toString());
                returnList.add(sceneDTO);
            }
        }
    }

    private void getSupplementSetCancelCure(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<PatientDiseaseDTO> patientDiseaseList = emrRemotePlus.selectSupplementSetCancelCure(createTime);
        if (CollectionUtils.isNotEmpty(patientDiseaseList)) {
            for (PatientDiseaseDTO date : patientDiseaseList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(date.getUcPatientId());
                sceneDTO.setUcDoctorId(date.getUcDoctorId());
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.SUPPLEMENT_SET_CANCEL_CURE.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.SUPPLEMENT_SET_CANCEL_CURE.getDescription());
                sceneDTO.setRecordHitSceneTime(date.getCreateAt());
                sceneDTO.setRecordHitBusinessId(date.getId());
                returnList.add(sceneDTO);
            }
        }
    }

    private void getRecommendSetNoCure(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<MedicationRecommendDTO> medicationRecommendList = recomFeignPlus.selectConsultSetCancelCure(createTime);
        if (CollectionUtils.isNotEmpty(medicationRecommendList)) {
            for (MedicationRecommendDTO date : medicationRecommendList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(date.getUcPatientId());
                sceneDTO.setUcDoctorId(date.getUcDoctorId());
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.CONSULT_SET_CANCEL_CURE.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.CONSULT_SET_CANCEL_CURE.getDescription());
                sceneDTO.setRecordHitSceneTime(date.getCreatedAt());
                sceneDTO.setRecordHitBusinessId(date.getId().toString());
                returnList.add(sceneDTO);
            }
        }
    }

    private void getConsultUnRecommend(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<CureConsultPatientDateVO> consultPatientDateList = patientFeignPlus.selectConsultUnRecommend(createTime);
        if (CollectionUtils.isNotEmpty(consultPatientDateList)) {
            for (CureConsultPatientDateVO date : consultPatientDateList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(date.getUcPatientId());
                sceneDTO.setUcDoctorId(date.getUcDoctorId());
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.CONSULT_UN_RECOMMEND.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.CONSULT_UN_RECOMMEND.getDescription());
                sceneDTO.setRecordHitSceneTime(date.getCreateAt());
                sceneDTO.setRecordHitBusinessId(date.getId());
                returnList.add(sceneDTO);
            }
        }
    }

    private void getPatientBindNoConsult(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<PatientPersonalDoctorDTO> patientPersonalDoctorList = userFeignPlus.selectPatientBindingUnConsult(createTime);
        if (CollectionUtils.isNotEmpty(patientPersonalDoctorList)) {
            for (PatientPersonalDoctorDTO date : patientPersonalDoctorList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(date.getUcPatientId());
                sceneDTO.setUcDoctorId(date.getUcDoctorId());
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.PATIENT_BINDING_UN_CONSULT.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.PATIENT_BINDING_UN_CONSULT.getDescription());
                sceneDTO.setRecordHitSceneTime(date.getCreateAt());
                sceneDTO.setRecordHitBusinessId(date.getId());
                returnList.add(sceneDTO);
            }
        }
    }

    private void getPatientNoBindDoctor(LocalDateTime createTime, List<RequireFollowHitSceneDTO> returnList) {
        List<PatientVO> patientList = patientFeignPlus.selectPatientUnBindingDoctorByDate(createTime);
        if (CollectionUtils.isNotEmpty(patientList)) {
            for (PatientVO date : patientList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(date.getUcUserId());
                sceneDTO.setUcDoctorId(0L);
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getDescription());
                sceneDTO.setRecordHitSceneTime(date.getCreatedAt());
                sceneDTO.setRecordHitBusinessId(date.getId().toString());
                returnList.add(sceneDTO);
            }
        }
    }

    /**
     * 比较自动判定时间和健管创建的时间，并进行移除
     */
    private List<RequireFollowHitSceneDTO> buildRequireFollowHitSceneDtoList(List<RequireFollowHitSceneDTO> returnList, LocalDateTime createTime) {
        Map<String, RequireFollowHitSceneDTO> uniqueMap = returnList.stream()
                .collect(Collectors.toMap(
                        dto -> dto.getUcPatientId() + "_" + dto.getUcDoctorId(),
                        dto -> dto,
                        (existing, replacement) -> replacement.getRecordHitSceneTime().compareTo(existing.getRecordHitSceneTime()) > 0
                                ? replacement
                                : existing
                ));
        List<RequireFollowHitSceneDTO> requireFollowHitSceneDtoS = new ArrayList<>(uniqueMap.values());

        // 比较自动判定时间和健管创建的时间
        Date from = DateUtil.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date to = DateUtil.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<RequireFollowRecord> daCreateList = this.list(Wrappers.<RequireFollowRecord>lambdaQuery()
                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue())
                .eq(RequireFollowRecord::getRecordHitScene, RequireFollowHitSceneEnum.INITIAL_STATUS_OR_DA_SUBMIT.getValue())
                .between(RequireFollowRecord::getChangedAt, from, to)
                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
        );
        if (CollectionUtils.isNotEmpty(daCreateList)) {
            // 创建一个 Map 方便快速查找，以 "ucPatientId,ucDoctorId" 为 key
            Map<String, RequireFollowRecord> daCreateMap = daCreateList.stream()
                    .collect(Collectors.toMap(
                            record -> record.getUcPatientId() + "," + record.getUcDoctorId(),
                            record -> record,
                            (existing, replacement) -> existing
                    ));

            // 过滤 requireFollowHitSceneDTOS
            requireFollowHitSceneDtoS.removeIf(hitSceneDTO -> {
                String key = hitSceneDTO.getUcPatientId() + "," + hitSceneDTO.getUcDoctorId();
                RequireFollowRecord matchedRecord = daCreateMap.get(key);
                // 如果存在匹配的记录，并且 recordHitSceneTime 小于等于 createdAt，则移除
                return matchedRecord != null &&
                        hitSceneDTO.getRecordHitSceneTime().compareTo(matchedRecord.getCreatedAt()) <= 0;
            });
        }
        return requireFollowHitSceneDtoS;
    }

    /**
     * 通用方法，设置为取消推送
     * 入参未医生、患者id
     */
    private List<RequireFollowRecord> updateRequireFollowToUnSend(List<RequireFollowHitSceneDTO> requireFollowRecords, List<Long> ucPatientIds) {
        if (CollectionUtils.isEmpty(requireFollowRecords)) {
            return new ArrayList<>();
        }
        // 1.先查询患者未绑定的数据
        List<Long> ucPatientIdList = requireFollowRecords.stream().map(RequireFollowHitSceneDTO::getUcPatientId).distinct().collect(Collectors.toList());
        List<RequireFollowRecord> patientList = this.list(Wrappers.<RequireFollowRecord>lambdaQuery()
                .in(RequireFollowRecord::getUcPatientId, ucPatientIdList)
                .eq(RequireFollowRecord::getUcDoctorId, YesNoEnum.NO.getValue())
                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue())
                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
        );

        // 2.再查询医患间组合的数据，过滤医生为0或者为null的数据
        List<RequireFollowRecord> patientDoctorList = new ArrayList<>();
        List<RequireFollowHitSceneDTO> bindingList = requireFollowRecords.stream()
                .filter(dto -> dto.getUcDoctorId() != null && !Objects.equals(dto.getUcDoctorId(),0L))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(bindingList)) {
            log.info("需求跟踪更新为取消推送，获取存在医生id的列表：{}", bindingList);
            LambdaQueryWrapper<RequireFollowRecord> PatientDoctorWrapper = new LambdaQueryWrapper<>();
            // 构造条件：患者和医生的组合，以及最早的创建时间
            PatientDoctorWrapper.and(wrapper -> {
                for (RequireFollowHitSceneDTO req : bindingList) {
                    wrapper.or(subWrapper -> {
                        subWrapper.eq(req.getUcPatientId() != null, RequireFollowRecord::getUcPatientId, req.getUcPatientId())
                                .eq(req.getUcDoctorId() != null, RequireFollowRecord::getUcDoctorId, req.getUcDoctorId())
                                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
                    });
                }
            });
            patientDoctorList = this.list(PatientDoctorWrapper);
        }

        // 3.数据组合，并更新为取消推送
        if (CollectionUtils.isEmpty(patientDoctorList) && CollectionUtils.isEmpty(patientList)) {
            return new ArrayList<>();
        }

        //更新为取消推送
        List<RequireFollowRecord> updateList = new ArrayList<>();
        updateList.addAll(patientList);
        updateList.addAll(patientDoctorList);
        Iterator<RequireFollowRecord> iterator = updateList.iterator();
        while (iterator.hasNext()) {
            RequireFollowRecord record = iterator.next();
            record.setRecordSendStatus(RequireFollowSendStatusEnum.UN_PUSHED.getValue());
            // 为测试验证使用
            if (CollectionUtils.isNotEmpty(ucPatientIds) && !ucPatientIds.contains(record.getUcPatientId())) {
                iterator.remove(); // 安全地移除当前元素
            }
        }

        if (preGeneratedRequireRecordInsert) {
            log.info("更新需求跟踪预生成重复数据为取消推送:{}",updateList);
            this.updateBatchById(updateList);
        }
        return updateList;
    }

    /**
     * 通用方法，配合updateRequireFollowToUnSend使用，新增数据
     */
    private void insertRequireFollowRecord(List<RequireFollowHitSceneDTO> requireFollowRecords, List<RequireFollowRecord> updateRequireList, List<Long> ucPatientIds) {
        Map<Long, RequireFollowRecord> patientIdToRecordMap = buildPatientIdToRecordMap(updateRequireList);
        Map<String, RequireFollowRecord> patientDoctorToRecordMap = buildPatientDoctorToRecordMap(updateRequireList);

        // 新增需求跟踪
        List<RequireFollowRecord> insertList = new ArrayList<>();
        for (RequireFollowHitSceneDTO scene : requireFollowRecords) {
            RequireFollowRecord insertRecord = buildRequireFollowRecord(scene);
            RequireFollowRecord patientRequire = patientIdToRecordMap.get(insertRecord.getUcPatientId());
            if (Objects.nonNull(patientRequire)) {
                insertRecord.setParentRecordId(patientRequire.getId());
                insertRecord.setParentRecordIdJson(setParentRecordIdJson(patientRequire.getParentRecordIdJson(), patientRequire.getId().toString()));
            }

            RequireFollowRecord patientDoctorRequire = patientDoctorToRecordMap.get(insertRecord.getUcPatientId() + "," + insertRecord.getUcDoctorId());
            if (Objects.nonNull(patientDoctorRequire)) {
                insertRecord.setParentRecordId(patientDoctorRequire.getId());
                insertRecord.setParentRecordIdJson(setParentRecordIdJson(patientDoctorRequire.getParentRecordIdJson(), patientDoctorRequire.getId().toString()));
            }
            // 为测试验证使用
            if (CollectionUtils.isNotEmpty(ucPatientIds) && !ucPatientIds.contains(insertRecord.getUcPatientId())) {
                continue;
            }
            insertList.add(insertRecord);
        }
        log.info("需求跟踪工单预生产，保存需求跟踪结果记录表 insertList：{}", insertList);
        if (preGeneratedRequireRecordInsert && CollectionUtils.isNotEmpty(insertList)) {
            this.saveBatch(insertList);
        }
    }

    /**
     * 健管提交需求跟踪，与系统自动生成存在差异，新写一个创建方法
     */
    private void daInsertRequireFollowRecord(RequireFollowSubmitRecordRequest request, List<RequireFollowRecord> updateRequireList) {
        Map<Long, RequireFollowRecord> patientIdToRecordMap = buildPatientIdToRecordMap(updateRequireList);
        Map<String, RequireFollowRecord> patientDoctorToRecordMap = buildPatientDoctorToRecordMap(updateRequireList);
        // 新增需求跟踪
        RequireFollowRecord followRecord = BeanUtil.copyProperties(request, RequireFollowRecord.class);
        followRecord.setRecordSendStatus(RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
        if (Objects.equals(request.getUnFollowRecord(), YesNoEnum.YES.getValue())) {
            followRecord.setRecordSendStatus(RequireFollowSendStatusEnum.NOT_NEED_FOLLOW.getValue());
        }

        followRecord.setRecordHitScene(RequireFollowHitSceneEnum.INITIAL_STATUS_OR_DA_SUBMIT.getValue());
        followRecord.setRecordHitSceneDetail(RequireFollowHitSceneEnum.INITIAL_STATUS_OR_DA_SUBMIT.getDescription());
        followRecord.setOperatorId(request.getUcUserId());
        followRecord.setOperatorRule(request.getRole());
        followRecord.setCreatedBy(request.getUcUserId());
        followRecord.setChangedBy(request.getUcUserId());
        if (CollectionUtils.isNotEmpty(updateRequireList) && Objects.nonNull(updateRequireList.get(0)) && Objects.nonNull(updateRequireList.get(0).getRecordHitScene())) {
            followRecord.setBeforeRecordHitScene(updateRequireList.get(0).getRecordHitScene());
        }
        RequireFollowRecord patientRequire = patientIdToRecordMap.get(followRecord.getUcPatientId());
        if (Objects.nonNull(patientRequire)) {
            followRecord.setParentRecordId(patientRequire.getId());
            followRecord.setParentRecordIdJson(setParentRecordIdJson(patientRequire.getParentRecordIdJson(), patientRequire.getId().toString()));
        }

        RequireFollowRecord patientDoctorRequire = patientDoctorToRecordMap.get(followRecord.getUcPatientId() + "," + followRecord.getUcDoctorId());
        if (Objects.nonNull(patientDoctorRequire)) {
            followRecord.setParentRecordId(patientDoctorRequire.getId());
            followRecord.setParentRecordIdJson(setParentRecordIdJson(patientDoctorRequire.getParentRecordIdJson(), patientDoctorRequire.getId().toString()));
        }
        // 补充时间
        if (Objects.nonNull(request.getFollowRecordNextTime())) {
            String followRecordNextTime = request.getFollowRecordNextTime() + " 00:00:00";
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime localDateTime = LocalDateTime.parse(followRecordNextTime, formatter);
            followRecord.setFollowRecordNextTime(DateUtil.getTimeFromPlusAndHour(localDateTime, 0, preGeneratedRequireRecordHours, 0, 0));
        }
        log.info("健管提交保存需求跟踪结果：{}", followRecord);
        this.save(followRecord);
    }

    private RequireFollowRecord buildRequireFollowRecord(RequireFollowHitSceneDTO scene) {
        RequireFollowRecord followRecord = new RequireFollowRecord();
        followRecord.setUcPatientId(scene.getUcPatientId());
        followRecord.setUcDoctorId(scene.getUcDoctorId());
        followRecord.setRecordSendStatus(RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
        followRecord.setRecordHitScene(scene.getRecordHitScene());
        followRecord.setRecordHitSceneDetail(scene.getRecordHitSceneDetail());
        followRecord.setRecordHitBusinessId(scene.getRecordHitBusinessId());
        //实际的行为是昨天，创建是今天，所以预计生成需要-1
        followRecord.setFollowRecordNextTime(DateUtil.getTimeFromPlusAndHour(null, preGeneratedRequireRecordDays - 1, preGeneratedRequireRecordHours, 0, 0));
        return followRecord;
    }

    /**
     * 设置父记录ID的方法
     */
    private String setParentRecordIdJson(String oldParentRecordIdJson, String newParentRecordId) {
        // 如果 newParentRecordId 超出最大长度限制，则直接返回 "0"
        String newParentRecordIdJson = Objects.equals(oldParentRecordIdJson, YesNoEnum.NO.getValue().toString())
                ? newParentRecordId
                : oldParentRecordIdJson + "," + newParentRecordId;

        return newParentRecordIdJson.length() > maxParentRecordIdLength ? "0" : newParentRecordIdJson;
    }

    /**
     * 根据日期查询需要推送的需求跟踪
     */
    private List<RequireFollowRecord> getWaitPushRequireFollowByDate(LocalDateTime localDateTime) {
        Date from = DateUtil.getLocalDateDayStartConvertToDate(localDateTime.toLocalDate());
        Date to = DateUtil.getLocalDateDayEndConvertToDate(localDateTime.toLocalDate());
        List<RequireFollowRecord> sendRecordList = this.list(Wrappers.<RequireFollowRecord>lambdaQuery()
                .eq(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.WAIT_PUSH.getValue())
                .between(RequireFollowRecord::getFollowRecordNextTime, from, to)
                .eq(RequireFollowRecord::getDeletedFlag, YesNoEnum.NO.getValue())
        );
        return sendRecordList;
    }

    /**
     * 根据医患获取打点
     */
    @Override
    public List<RequireFollowHitSceneDTO> sceneRequireFollowForUcPatientIdAndUcDoctorId(List<RequireFollowRecord> sendRecordList) {
        List<RequireFollowPatientDoctorDTO> list = new ArrayList<>();
        for (RequireFollowRecord record : sendRecordList) {
            RequireFollowPatientDoctorDTO dto = new RequireFollowPatientDoctorDTO();
            dto.setUcDoctorId(record.getUcDoctorId());
            dto.setUcPatientId(record.getUcPatientId());
            list.add(dto);
        }
        List<RequireFollowHitSceneDTO> returnList = new ArrayList<>();
        //1.先处理未绑定医生的情况，批量查询，第一步处理后还是没有医生的，打上未绑定标签，并去除
        buildBindingRequireList(list, returnList);
        if (CollectionUtils.isEmpty(list)) {
            log.info("实际生成需求话术的场景全部为患者未绑定医生:{}", returnList);
            return returnList;
        }
        //2.因为针对医患一对一的情况，只能通过for实现，批量查询底层相同
        for (RequireFollowPatientDoctorDTO data : list) {
            Long ucPatientId = data.getUcPatientId();
            Long ucDoctorId = data.getUcDoctorId();
            //查询最后一次问诊
            CureConsultPatientDateVO consultRecently = cureFeignPlus.getOnlyConsultRecently(ucPatientId, ucDoctorId);
            //查询最后一次开方
            MedicationRecommendDTO medicationRecommendRecently = recomFeignPlus.selectMedicationRecommendRecently(ucPatientId, ucDoctorId);
            //查询最后一次补充诊疗记录
            PatientDiseaseDTO supplementRecently = emrRemotePlus.selectSupplementRecently(ucPatientId, ucDoctorId);
            //查询最后一次复诊预约
            CureReserveInfoResponse cureRecently = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
            //查询最后一次单开健康辅助方
            HealthPrescirptUnCureDTO healthPrescirptUnCure = recomFeignPlus.selectHealthRecommendRecently(ucPatientId, ucDoctorId);
            //获取四个时间，进行大小的比对，上面四个可能返回的是null
            buildCreateRequireReturn(returnList, consultRecently, medicationRecommendRecently, supplementRecently, cureRecently, healthPrescirptUnCure, ucPatientId, ucDoctorId);
        }
        return returnList;
    }

    /**
     * 查询入参医生不存在的数据，如果存在绑定，则返回医患信息，打上标签，并去除没有医生的信息
     */
    private void buildBindingRequireList(List<RequireFollowPatientDoctorDTO> list, List<RequireFollowHitSceneDTO> returnList) {
        List<RequireFollowPatientDoctorDTO> getBindingList = list.stream()
                .filter(dto -> (dto.getUcDoctorId() == null || dto.getUcDoctorId() == 0))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(getBindingList)) {
            return;
        }
        //去除医生不存在的数据
        list.removeAll(getBindingList);
        //根据患者列表获取医生列表
        List<PatientPersonalDoctorDTO> newBindingPatientList = userFeignPlus.selectPatientBindingByUcPatientIds(getBindingList.stream().map(RequireFollowPatientDoctorDTO::getUcPatientId).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(newBindingPatientList)) {
            //发送时发现，仍然未绑定医生
            for (RequireFollowPatientDoctorDTO requireFollow : getBindingList) {
                RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                sceneDTO.setUcPatientId(requireFollow.getUcPatientId());
                sceneDTO.setUcDoctorId(0L);
                sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue());
                sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getDescription());
                returnList.add(sceneDTO);
            }
        } else {
            //存在发送时，有绑定医生的情况
            Map<Long, List<PatientPersonalDoctorDTO>> newBandingPatientMap = newBindingPatientList.stream().collect(Collectors.groupingBy(PatientPersonalDoctorDTO::getUcPatientId));
            Map<Long, RequireFollowPatientDoctorDTO> patientRequireMap = getBindingList.stream().collect(Collectors.toMap(RequireFollowPatientDoctorDTO::getUcPatientId, Function.identity(), (existing, replacement) -> existing));
            for (Long ucBandingPatientId : patientRequireMap.keySet()) {
                if (Objects.isNull(newBandingPatientMap.get(ucBandingPatientId))) {
                    //依旧没有绑定医生的，去除，并打上未绑定医生标签
                    RequireFollowHitSceneDTO sceneDTO = new RequireFollowHitSceneDTO();
                    sceneDTO.setUcPatientId(ucBandingPatientId);
                    sceneDTO.setUcDoctorId(0L);
                    sceneDTO.setRecordHitScene(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue());
                    sceneDTO.setRecordHitSceneDetail(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getDescription());
                    returnList.add(sceneDTO);
                    continue;
                }

                //绑定医生的，存入新的医患信息
                List<PatientPersonalDoctorDTO> patientVOList = newBandingPatientMap.get(ucBandingPatientId);
                List<RequireFollowPatientDoctorDTO> addRequireList = new ArrayList<>();
                for (PatientPersonalDoctorDTO dto : patientVOList) {
                    RequireFollowPatientDoctorDTO addDto = new RequireFollowPatientDoctorDTO();
                    addDto.setUcPatientId(dto.getUcPatientId());
                    addDto.setUcDoctorId(dto.getUcDoctorId());
                    addRequireList.add(addDto);
                }
                list.addAll(addRequireList);
            }
        }

        // 获取所有医生不存在或者为0的数据，查询患者注册实际时间为命中时间
        List<RequireFollowHitSceneDTO> unBindingPatient = returnList.stream()
                .filter(dto -> dto.getUcDoctorId() != null && dto.getUcDoctorId() == 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(unBindingPatient)) {
            return;
        }
        List<Long> ucPatientIds = unBindingPatient.stream().map(RequireFollowHitSceneDTO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientVO> patientVOS = patientFeignPlus.selectByUcUserIdsPost(ucPatientIds);
        log.info("需求跟踪实际生成，患者仍然未绑定，获取患者创建实际时间:{}", patientVOS);
        if (CollectionUtils.isEmpty(patientVOS)) {
            return;
        }
        Map<Long, PatientVO> patientVOMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity(), (existing, replacement) -> existing));
        for (RequireFollowHitSceneDTO dto : returnList) {
            if (Objects.nonNull(patientVOMap.get(dto.getUcPatientId()))) {
                dto.setRecordHitSceneTime(patientVOMap.get(dto.getUcPatientId()).getCreatedAt());
                dto.setPushHitBusinessId(patientVOMap.get(dto.getUcPatientId()).getId().toString());
            }
        }
    }

    /**
     * 根据更新列表构建仅患者存在的map
     */
    private Map<Long, RequireFollowRecord> buildPatientIdToRecordMap(List<RequireFollowRecord> updateRequireList) {
        Map<Long, RequireFollowRecord> patientIdToRecordMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(updateRequireList)) {
            // recordHitScene 为 1 的拆分为 Map，以 ucPatientId 为 key，RequireFollowRecord 为 value
            patientIdToRecordMap = updateRequireList.stream()
                    .filter(record -> record.getRecordHitScene().equals(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue()))
                    .collect(Collectors.toMap(
                            RequireFollowRecord::getUcPatientId,
                            record -> record,
                            (existing, replacement) -> existing
                    ));
        }

        return patientIdToRecordMap;
    }

    /**
     * 根据更新列表构建患者+医生存在的map
     */
    private Map<String, RequireFollowRecord> buildPatientDoctorToRecordMap(List<RequireFollowRecord> updateRequireList) {
        Map<String, RequireFollowRecord> patientDoctorToRecordMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(updateRequireList)) {
            // 从 updateRequireList 中去除 recordHitScene 为 1 的记录，并拆分为 Map
            // 以 "ucPatientId,ucDoctorId" 为 key，RequireFollowRecord 为 value
            patientDoctorToRecordMap = updateRequireList.stream()
                    .filter(record -> !record.getRecordHitScene().equals(RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue()))
                    .collect(Collectors.toMap(
                            record -> record.getUcPatientId() + "," + record.getUcDoctorId(),
                            record -> record,
                            (existing, replacement) -> existing
                    ));
        }

        return patientDoctorToRecordMap;
    }

    /**
     * 根据时间对比标签值，RequireFollowHitSceneEnum
     * 如果都为空，标签PATIENT_BINDING_UN_CONSULT；
     * 如果consultDate最大，为标签CONSULT_UN_RECOMMEND；
     * 如果recommendDate最大并且recommendNeedCure为1，标签CONSULT_SET_CANCEL_CURE；
     * 如果supplementDate最大并且supplementNeedCure为1，标签SUPPLEMENT_SET_CANCEL_CURE；
     * 如果healthPreDate最大并且healthNeedCure为1，标签SINGLE_HEALTH_RECOMMEND_SET_UN_CURE；
     * 如果cureDate存在，则存在预约单，不增加returnList
     */
    private void buildCreateRequireReturn(List<RequireFollowHitSceneDTO> returnList,
                                          CureConsultPatientDateVO consultRecently,
                                          MedicationRecommendDTO medicationRecommendRecently,
                                          PatientDiseaseDTO supplementRecently,
                                          CureReserveInfoResponse cureRecently,
                                          HealthPrescirptUnCureDTO healthPrescirptUnCure,
                                          Long ucPatientId,
                                          Long ucDoctorId) {
        Date consultDate = Objects.isNull(consultRecently) ? null : consultRecently.getCreateAt();
        Date recommendDate = Objects.isNull(medicationRecommendRecently) ? null : medicationRecommendRecently.getCreatedAt();
        Date supplementDate = Objects.isNull(supplementRecently) ? null : supplementRecently.getCreateAt();
        Date cureDate = Objects.isNull(cureRecently) ? null : cureRecently.getCreatedAt();
        Date healthPreDate = Objects.isNull(healthPrescirptUnCure) ? null : healthPrescirptUnCure.getCreatedAt();
        Integer recommendNeedCure = Objects.isNull(medicationRecommendRecently) ? null : medicationRecommendRecently.getNotNeedReserve();
        Integer supplementNeedCure = Objects.isNull(supplementRecently) ? null : supplementRecently.getNotNeedReserve();
        Integer healthNeedCure = Objects.isNull(healthPrescirptUnCure) ? null : healthPrescirptUnCure.getNoCureReserve();
        // 确定最大时间
        Date maxDate = Stream.of(consultDate, recommendDate, supplementDate, cureDate, healthPreDate)
                .filter(Objects::nonNull)
                .max(Date::compareTo)
                .orElse(null);

        // 初始化枚举值
        RequireFollowHitSceneEnum label = null;
        String id = null;

        // 判断逻辑，设置标签
        if (Objects.nonNull(cureDate)){
            //预约单存在，不推送
            log.info("预约单存在不进行推送 cureDate:{} ucPatientId:{} ucDoctorId:{} cureId:{}", cureDate, ucPatientId, ucDoctorId, cureRecently.getReserveId());
            return;
        } else if (Objects.isNull(maxDate)) {
            label = RequireFollowHitSceneEnum.PATIENT_BINDING_UN_CONSULT;
        } else if (maxDate.equals(consultDate)) {
            label = RequireFollowHitSceneEnum.CONSULT_UN_RECOMMEND;
            id = Objects.isNull(consultRecently.getId()) ? null : consultRecently.getId();
        } else if (maxDate.equals(recommendDate) && Objects.equals(recommendNeedCure, 1)) {
            label = RequireFollowHitSceneEnum.CONSULT_SET_CANCEL_CURE;
            id = Objects.isNull(medicationRecommendRecently.getId()) ? null : medicationRecommendRecently.getId().toString();
        } else if (maxDate.equals(supplementDate) && Objects.equals(supplementNeedCure, 1)) {
            label = RequireFollowHitSceneEnum.SUPPLEMENT_SET_CANCEL_CURE;
            id = Objects.isNull(supplementRecently.getId()) ? null : supplementRecently.getId();
        } else if (maxDate.equals(healthPreDate) && Objects.equals(healthNeedCure, 1)) {
            label = RequireFollowHitSceneEnum.SINGLE_HEALTH_RECOMMEND_SET_UN_CURE;
            id = Objects.isNull(healthPrescirptUnCure.getId()) ? null : String.valueOf(healthPrescirptUnCure.getId());
        }

        // 添加结果到返回列表，仅当标签不为空时
        if (label != null) {
            RequireFollowHitSceneDTO result = new RequireFollowHitSceneDTO();
            result.setUcDoctorId(ucDoctorId);
            result.setUcPatientId(ucPatientId);
            result.setRecordHitScene(label.getValue());
            result.setRecordHitSceneDetail(label.getDescription());
            result.setRecordHitSceneTime(maxDate);
            result.setPushHitBusinessId(id);
            // 患者绑定未发起问诊，拿绑定时间
            if (Objects.equals(label, RequireFollowHitSceneEnum.PATIENT_BINDING_UN_CONSULT) && Objects.isNull(maxDate)) {
                PatientPersonalDoctorDTO dto = userFeignPlus.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
                if (Objects.nonNull(dto)
                        && Objects.equals(dto.getRelationFlag(), YesNoEnum.NO.getValue())
                        && Objects.nonNull(dto.getCreateAt())) {
                    result.setRecordHitSceneTime(dto.getCreateAt());
                    result.setPushHitBusinessId(dto.getUcPatientId().toString());
                }
            }
            returnList.add(result);
        }
    }

    /**
     * 发放需求跟踪话术列表
     */
    private List<RequireFollowSendMessageMqMsg> sendCreateRequireFollowRecord(List<RequireFollowRecord> sendRecordList, List<RequireFollowHitSceneDTO> hitSceneDTOList, LocalDateTime localDateTime) {
        // 1.过滤命中标签是当天的数据，并转发为map
        Map<String, RequireFollowHitSceneDTO> hitSceneMap = filterAndMapHitSceneDTOList(hitSceneDTOList, localDateTime);
        if (hitSceneMap.isEmpty()){
            return new ArrayList<>();
        }
        // 2.遍历 sendRecordList 并匹配对应的 hitSceneDTO
        List<RequireFollowSendMessageMqMsg> sendMessageList = new ArrayList<>();
        for (RequireFollowRecord record : sendRecordList) {
            String key = record.getUcDoctorId() + "_" + record.getUcPatientId();
            // 查找匹配的 RequireFollowHitSceneDTO
            RequireFollowHitSceneDTO hitSceneDTO = hitSceneMap.get(key);
            if (Objects.nonNull(hitSceneDTO) && Objects.nonNull(hitSceneDTO.getRecordHitSceneTime())) {
                // 命中的存入发放的list中。健管提交的没有动作，不会命中
                if (Objects.equals(hitSceneDTO.getRecordHitScene(), record.getRecordHitScene())) {
                    sendMessageList.add(BeanUtil.copyProperties(record, RequireFollowSendMessageMqMsg.class));
                    continue;
                }
                // 如果是健管提交的，并且时间大于实际标签，存在发放的list中
                if (Objects.equals(record.getRecordHitScene(), RequireFollowHitSceneEnum.INITIAL_STATUS_OR_DA_SUBMIT.getValue())
                        && record.getChangedAt().after(hitSceneDTO.getRecordHitSceneTime())) {
                    RequireFollowSendMessageMqMsg requireFollowSendMessageMqMsg = BeanUtil.copyProperties(record, RequireFollowSendMessageMqMsg.class);
                    requireFollowSendMessageMqMsg.setRecordHitScene(hitSceneDTO.getRecordHitScene());
                    sendMessageList.add(requireFollowSendMessageMqMsg);
                }
            }
        }
        return sendMessageList;
    }

    /**
     * 实际发放的列表
     */
    private Map<String, RequireFollowHitSceneDTO> filterAndMapHitSceneDTOList(List<RequireFollowHitSceneDTO> hitSceneDTOList, LocalDateTime localDateTime) {
        // 过滤掉当天的记录
        return hitSceneDTOList.stream()
                .filter(hitSceneDTO -> {
                    // 获取 recordHitSceneTime 的日期部分
                    if (hitSceneDTO.getRecordHitSceneTime() != null) {
                        Instant instant = hitSceneDTO.getRecordHitSceneTime().toInstant();
                        LocalDateTime recordHitSceneLocalDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
                        // 过滤掉当天记录
                        return !recordHitSceneLocalDateTime.toLocalDate().isEqual(localDateTime.toLocalDate());
                    }
                    return false;
                })
                .collect(Collectors.toMap(
                        hitSceneDTO -> hitSceneDTO.getUcDoctorId() + "_" + hitSceneDTO.getUcPatientId(),
                        Function.identity(),
                        (existing, replacement) -> existing
                ));
    }

    /**
     * 发放需求跟踪消息
     */
    private void sendRequireFollowMsg(List<RequireFollowSendMessageMqMsg> sendMsgList) {
        int totalSize = sendMsgList.size();
        int partitionCount = (int) Math.ceil((double) totalSize / createGenerateLimitSize);

        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * createGenerateLimitSize;
            int toIndex = Math.min(fromIndex + createGenerateLimitSize, totalSize);
            List<RequireFollowSendMessageMqMsg> partition = sendMsgList.subList(fromIndex, toIndex);
            // 处理分组后的数据
            processPartition(partition, i * createGenerateSendSeconds, i);
        }
    }

    private void processPartition(List<RequireFollowSendMessageMqMsg> partition, Integer delaySeconds, Integer sendPartitionNum) {
        // 处理拆分后的每一份数据
        log.info("实际发送卡片-处理一份拆分数据，共 {} 条", partition.size());
        RequireFollowSendPartitionMqMsg sendPartitionMqMsg = new RequireFollowSendPartitionMqMsg();
        sendPartitionMqMsg.setSendMessageMqMsgList(partition);
        sendPartitionMqMsg.setSendPartitionNum(sendPartitionNum);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(requireMsgSendTopic, null, delaySeconds, sendPartitionMqMsg);
    }

    private List<RequireFollowRecord> updateCreatePushHitBuildList(List<RequireFollowRecord> sendRecordList, List<RequireFollowHitSceneDTO> hitSceneDTOList, LocalDateTime localDateTime) {
        // 1.过滤命中标签是当天的数据，并转发为map
        Map<String, RequireFollowHitSceneDTO> hitSceneMap = filterAndMapHitSceneDTOList(hitSceneDTOList, localDateTime);
        if (hitSceneMap.isEmpty()) {
            return new ArrayList<>();
        }

        List<RequireFollowRecord> returnList = new ArrayList<>();
        for (RequireFollowRecord record : sendRecordList) {
            String key = record.getUcDoctorId() + "_" + record.getUcPatientId();
            // 查找匹配的 RequireFollowHitSceneDTO
            RequireFollowHitSceneDTO hitSceneDTO = hitSceneMap.get(key);
            if (Objects.nonNull(hitSceneDTO)){
                record.setPushHitScene(hitSceneDTO.getRecordHitScene());
                record.setPushHitSceneDetail(hitSceneDTO.getRecordHitSceneDetail());
                record.setPushHitBusinessId(hitSceneDTO.getPushHitBusinessId());
                returnList.add(record);
            }
        }
        return returnList;
    }


    // 验证工单时间是否为默认时间
    private boolean isDefaultDealTime(LocalDateTime dealTime) {
        String timeString = "1970-01-01 00:00:00";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime defaultTime = LocalDateTime.parse(timeString, formatter);
        return defaultTime.equals(dealTime);
    }

    // 查询埋点记录
    private List<BusinessEventRecordResponse> getBusinessEventRecords(Long ucPatientId, Long ucDoctorId, LocalDateTime dealTime) {
        // 如果没有医生，获取患者的所有医患关系
        List<Long> eventUsers = new ArrayList<>();
        eventUsers.add(ucPatientId);
        if (Objects.isNull(ucDoctorId)) {
            //查询患者绑定的医生
            List<PatientPersonalDoctorDTO> patientPersonalDoctorDTOS = userFeignPlus.selectPatientBindingByUcPatientIds(Arrays.asList(ucPatientId));
            if (CollectionUtils.isNotEmpty(patientPersonalDoctorDTOS)) {
                List<Long> collect = patientPersonalDoctorDTOS.stream().map(PatientPersonalDoctorDTO::getUcDoctorId).distinct().collect(Collectors.toList());
                eventUsers.addAll(collect);
            }
        }

        BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
        request.setEventCategorys(Arrays.asList(EventCategoryEnum.PATIENT_GUIDE.getCategory(),
                EventCategoryEnum.CONSULT.getCategory(),
                EventCategoryEnum.PRESCRIPTION.getCategory()));
        request.setEventStartTime(dealTime);
        request.setEventEndTime(LocalDateTime.now());
        request.setEventTypes(Arrays.asList(PatientGuideTraceEventTypeEnum.BIND_DOCTOR.getValue(),
                EventTraceConstant.CONSULT_TRACE_TYPE_START,
                EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT,
                EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW,
                EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_BUY,
                EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID));
        request.setEventUsers(eventUsers);
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(request);
        if (CollectionUtils.isEmpty(businessEventRecordList)) {
            return new ArrayList<>();
        }

        //过滤健康辅助方
        return businessEventRecordList.stream().filter(i -> !Objects.equals(i.getBusinessType(), EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION)).collect(Collectors.toList());
    }

    // 获取患者名称
    private String getPatientName(Long ucPatientId) {
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        return (patientVO == null) ? null : patientVO.getName() != null ? patientVO.getName() : patientVO.getNickName();
    }

    // 解析埋点事件并返回需求跟踪对象
    private RequireFollowListVO parseEventToFollowListVO(BusinessEventRecordResponse recordResponse) throws JsonProcessingException {
        RequireFollowListVO requireFollow = new RequireFollowListVO();
        requireFollow.setId(recordResponse.getId());
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        requireFollow.setTime(recordResponse.getEventTime().format(dateTimeFormatter));
//        requireFollow.setUcPatientId(recordResponse.getEventUser());
        requireFollow.setEventBusinessId(recordResponse.getId());
        String eventContent = recordResponse.getEventContent();

        if (StringUtil.isBlank(eventContent)) {
            requireFollow.setUcDoctorId(null);
            return requireFollow;
        }

        extractDoctorIdFromEvent(eventContent, recordResponse.getEventType(), recordResponse.getEventUser(), requireFollow);
        requireFollow.setEventType(recordResponse.getEventType());
        return requireFollow;
    }

    // 提取事件内容中的医生ID
    private void extractDoctorIdFromEvent(String eventContent, String eventType, Long ucEventPatientId, RequireFollowListVO requireFollow) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(eventContent);
        switch (eventType) {
            case EventTraceConstant.BIND_DOCTOR_TRACE:
                requireFollow.setUcDoctorId(rootNode.get("ucDoctorId").asLong());
                requireFollow.setUcPatientId(rootNode.get("ucPatientId").asLong());
                return;
            case EventTraceConstant.CONSULT_TRACE_TYPE_START:
                requireFollow.setUcDoctorId(rootNode.get("cureConsult").get("doctorId").asLong());
                requireFollow.setUcPatientId(rootNode.get("cureConsult").get("patientId").asLong());
                requireFollow.setCreatorType(rootNode.get("cureConsult").get("creatorType").asInt());
                return;
            case EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT:
                requireFollow.setUcDoctorId(rootNode.get("cureConsult").get("doctorId").asLong());
                requireFollow.setUcPatientId(rootNode.get("cureConsult").get("patientId").asLong());
                requireFollow.setCreatorType(rootNode.get("coreUserType").asInt());
                return;
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW:
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID:
                Long ucDoctorId = Optional.ofNullable(JSON.parseObject(eventContent))
                        .map(json -> json.getString("content"))
                        .map(JSONObject::parseObject)
                        .map(contentJson -> contentJson.getString("recommendBaseInfo"))
                        .map(JSONObject::parseObject)
                        .map(recommendJson -> recommendJson.getLong("ucDoctorId"))
                        .orElse(null);
                Long ucPatientId = Optional.ofNullable(JSON.parseObject(eventContent))
                        .map(json -> json.getString("content"))
                        .map(JSONObject::parseObject)
                        .map(contentJson -> contentJson.getString("recommendBaseInfo"))
                        .map(JSONObject::parseObject)
                        .map(recommendJson -> recommendJson.getLong("ucPatientId"))
                        .orElse(null);
                if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
                    return;
                }
                requireFollow.setUcDoctorId(ucDoctorId);
                requireFollow.setUcPatientId(ucPatientId);
                return;
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_BUY:
                requireFollow.setUcPatientId(ucEventPatientId);
                return;
            default:
                return;
        }
    }

    // 获取医生信息并返回Map
    private Map<Long, DoctorVO> getDoctorsInfo(List<Long> doctorIds) {
        List<DoctorVO> doctorVOS = doctorFeignPlus.selectByUcUserId(doctorIds);
        if (CollectionUtils.isEmpty(doctorVOS)) {
            log.warn("需求跟踪列表查询不存在医生信息");
            return Collections.emptyMap();
        }
        return doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, i -> i));
    }

    // 获取医生信息并返回Map
    private Map<Long, DaDoctorAssistantVO> getDaDoctorAssistantInfo(List<Long> ucDaDoctorList) {
        List<DaDoctorAssistantVO> daDoctorAssistantVOS = daDoctorAssistantFeignPlus.selectByUcUserIdList(ucDaDoctorList);
        if (CollectionUtils.isEmpty(daDoctorAssistantVOS)) {
            log.warn("需求跟踪列表查询不存在医助信息");
            return Collections.emptyMap();
        }
        return daDoctorAssistantVOS.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, i -> i));
    }

    // 更新标题
    private void updateTitles(List<RequireFollowListVO> followList, String patientName, Map<Long, DoctorVO> doctorMap, Map<Long, DaDoctorAssistantVO> daDoctorMap) {
        for (RequireFollowListVO item : followList) {
            String doctorName = "";
            String daDoctorName = "";
            if (Objects.nonNull(item.getUcDoctorId())) {
                DoctorVO doctorVO = doctorMap.get(item.getUcDoctorId());
                if (Objects.nonNull(doctorVO) && Objects.nonNull(doctorVO.getName())) {
                    doctorName = doctorVO.getName();
                }
            }
            String title = formatTitle(item.getEventType(), patientName, doctorName, item.getCreatorType());
            item.setTitle(title);
        }
    }

    // 格式化标题
    private String formatTitle(String eventType, String patientName, String doctorName, Integer creatorType) {
        switch (eventType) {
            case EventTraceConstant.BIND_DOCTOR_TRACE:
                return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_BIND_DOCTOR_TRACE, patientName, doctorName);
            case EventTraceConstant.CONSULT_TRACE_TYPE_START:
                if (Objects.equals(creatorType, CreatorTypeEnum.PATIENT.getValue())) {
                    return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_CONSULT_TRACE_PATIENT_TYPE_START, patientName, doctorName);
                }
                if (Objects.equals(creatorType, CreatorTypeEnum.DOCTOR.getValue())) {
                    return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_CONSULT_TRACE_DOCTOR_TYPE_START, doctorName, patientName);
                }
                return "";
            case EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT:
                if (Objects.equals(creatorType, CreatorTypeEnum.PATIENT.getValue())) {
                    return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_CONSULT_TRACE_PATIENT_TYPE_ACCEPT, patientName);
                }
                if (Objects.equals(creatorType, CreatorTypeEnum.DOCTOR.getValue())) {
                    return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_CONSULT_TRACE_DOCTOR_TYPE_ACCEPT, doctorName);
                }
                return "";
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW:
                return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_NEW, doctorName);
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID:
                return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_INVALID, doctorName);
            case EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_BUY:
                return String.format(DoctorAssistantConstant.REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_ORDER_BUY, patientName);
            default:
                return "";
        }
    }

    private HealthExtraInfo parseExtraInfoJson(String extraInfoJson) {
        Ensure.that(extraInfoJson).isNotNullOrEmpty().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return JSON.parseObject(extraInfoJson, HealthExtraInfo.class);
    }

    private void updateRequireFollowUnPushed(List<Long> requireFollowIdList){
        if (CollectionUtil.isEmpty(requireFollowIdList)) {
            return;
        }
        this.update(Wrappers.<RequireFollowRecord>lambdaUpdate().in(RequireFollowRecord::getId, requireFollowIdList)
                .set(RequireFollowRecord::getRecordSendStatus, RequireFollowSendStatusEnum.UN_PUSHED.getValue()));
    }


    private void unPushedRequireFollowList(List<RequireFollowRecord> sendRecordList, List<RequireFollowSendMessageMqMsg> sendMsgList) {
        // 提取 sendMsgList 中的所有 id
        Set<Long> sendMsgIds = sendMsgList.stream()
                .map(RequireFollowSendMessageMqMsg::getId)
                .collect(Collectors.toSet());

        // 筛选出 sendRecordList 中 id 不在 sendMsgIds 中的记录，并提取其 id
        List<Long> unPushedIds = sendRecordList.stream()
                .filter(requireFollowRecord -> !sendMsgIds.contains(requireFollowRecord.getId()))
                .map(RequireFollowRecord::getId)
                .collect(Collectors.toList());

        updateRequireFollowUnPushed(unPushedIds);
    }
}

