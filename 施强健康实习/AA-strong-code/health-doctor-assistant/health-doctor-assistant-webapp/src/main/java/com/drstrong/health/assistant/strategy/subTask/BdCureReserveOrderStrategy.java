package com.drstrong.health.assistant.strategy.subTask;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.DoctorAssistantCommonConstant;
import com.drstrong.health.assistant.constants.OperatorConstant;
import com.drstrong.health.assistant.constants.OperatorContentConstant;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;
import com.drstrong.health.assistant.enums.*;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.enums.SubTaskFinishFlagEnum;
import com.drstrong.health.assistant.enums.SubTaskStatusEnum;
import com.drstrong.health.assistant.enums.WorkOrderSubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.dto.AdSubTaskExtraContentDTO;
import com.drstrong.health.assistant.model.request.eventTrace.SubWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.WorkOrderProcessTraceEvent;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.QualityTraceDetectionVO;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.eventTrace.SubWorkOrderTraceEventFactory;
import com.drstrong.health.assistant.service.eventTrace.WorkOrderProcessTraceEventFactory;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.cure.CureReserveActionRecordInfo;
import com.drstrong.health.common.mq.FollowUpReminderSubTaskMqMsg;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.request.cure.ReservedConfirmV2Request;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.hospital.followup.FollowupHospitalConfigResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class BdCureReserveOrderStrategy extends SubTaskStrategy {

    private final static Long IS_PARENT = 0L;

    private String[] weekDays = {"", "周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    @Resource
    private IAdSubTaskRecordService adSubTaskRecordService;

    @Resource
    private IAdSubTaskRecordLogService adSubTaskRecordLogService;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private RedisUtils redisUtil;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DoctorFeignPlus doctorFeignPlus;

    @Autowired
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private ImFeignPro imFeignPro;

    @Resource
    private PhoneCallFeignPlus phoneCallFeignPlus;

    @Resource
    private ISmsInfoService smsInfoService;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private IWorkOrderService workOrderService;

    @Autowired
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Value("${rocketmq.doctor.assistant.followup.process.topic}")
    private String followProcessTopic;

    @Value("${limit.time.offset:2}")
    private int limitTimeOffset;

    @Value(value = "${doctor.assistant.require.follow.source.display.contents}")
    private String sourceDisplayContents;

    @Value("${doctor.assistant.hospital.default.name:杭州桐庐施强互联网医院}")
    private String hospitalDefaultName;

    @Value("${doctor.assistant.hospital.default.url:https://file.drstrong.cn/frontend/hospital-zj/strong.png}")
    private String hospitalDefaultUrl;

    @Value("${doctor.confirm.cache.expire.seconds:86400}")
    private Integer doctorConfirmCacheExpireSeconds;

    @Resource
    private IWorkOrderCenterFeignClient iWorkOrderCenterFeignClient;

    @Override
    public SubTaskBusinessTypeEnum getSubTaskBusinessTypeEnum() {
        return SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER;
    }

    @Override
    public ReserveSubTaskQueryListResponse reserveSubTaskQueryList(Long workOrderId) {
        ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse = new ReserveSubTaskQueryListResponse();
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId));

        if (CollectionUtil.isEmpty(adSubTaskRecords)) {
            throw new BusinessException("预约单子父待办信息为空");
        }
        Map<Long, List<String>> recordLog = searchRecordLog(adSubTaskRecords);

        buildParentTask(adSubTaskRecords.stream().filter(o -> IS_PARENT.equals(o.getParentTaskId())).collect(Collectors.toList()).get(0), recordLog, reserveSubTaskQueryListResponse);

        buildChildrenTask(adSubTaskRecords.stream().filter(o -> !IS_PARENT.equals(o.getParentTaskId())).collect(Collectors.toList()), recordLog, reserveSubTaskQueryListResponse);

        reserveSubTaskQueryListResponse.setLimitTime(DateUtil.offset(Date.from(adSubTaskRecords.get(0).getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()), DateField.DAY_OF_MONTH, limitTimeOffset));
        return reserveSubTaskQueryListResponse;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleSubTask(SubTaskUpdateRequest subTaskUpdateRequest) {

        Ensure.that(subTaskUpdateRequest.getTaskId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(subTaskUpdateRequest.getSubTaskBusinessType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(subTaskUpdateRequest.getOperatorEnum()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        subTaskUpdateRequest.setUcUserId(UserUtil.getUserId());
        subTaskUpdateRequest.setRole(UserUtil.getRole());

        //获取工单ID
        Long workOrderId = subTaskUpdateRequest.getWorkOrderId();
        AdSubTaskRecord oldAdSubTaskRecord = null;
        if (Objects.isNull(workOrderId)) {
            oldAdSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(subTaskUpdateRequest.getTaskId());
            AssertUtils.notNull(oldAdSubTaskRecord, "子待办记录不存在");
            workOrderId = oldAdSubTaskRecord.getWorkOrderId();
        }
        // 加锁控制并发 防止医生和销售同时处理  简单起见 所有操作都加锁
        String key = RedisKeyGenerator.getAdSubTaskRecordHandle(workOrderId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", key);
            throw new BusinessException("当前正在并发处理中，请稍后再试");
        }

        try {
            //校验taskId-子待办是否为失效或者已完成
            if (Objects.isNull(oldAdSubTaskRecord)) {
                oldAdSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(subTaskUpdateRequest.getTaskId());
                AssertUtils.notNull(oldAdSubTaskRecord, "子待办记录不存在");
            }
            if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(oldAdSubTaskRecord.getTaskStatus()) || SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(oldAdSubTaskRecord.getTaskStatus())) {
                log.error("子待办记录状态已变更");
                throw new BusinessException(SubTaskTipEnum.getDesc(oldAdSubTaskRecord.getTaskStatus()));
            }
            // 质检场景
            if (subTaskUpdateRequest.getHasQualityInspection()) {
                // 这里要做质检校验（判断一下是否通过了）
                Boolean verificationQualityInspection = verificationQualityInspection(subTaskUpdateRequest, oldAdSubTaskRecord);
                if (!verificationQualityInspection) {
                    log.error("质检校验未通过，无法完成子待办");
                    throw new BusinessException("质检校验未通过，无法完成子待办");
                }
            }

            switch (subTaskUpdateRequest.getOperatorEnum()) {
                case OperatorConstant.CONFIRM_AWARENESS:
                    //获取是否进行中状态
                    subTaskUpdateRequest.setTaskStatus((Objects.nonNull(oldAdSubTaskRecord) && Objects.nonNull(oldAdSubTaskRecord.getTaskStatus())) ? oldAdSubTaskRecord.getTaskStatus() : null);
                    handleConfirmAwareness(subTaskUpdateRequest);
                    break;
                case OperatorConstant.CONFIRM_FOLLOWUP_TIME:
                    reversedConfirmBatch(subTaskUpdateRequest);
                    break;
                case OperatorConstant.CONFIRM_UNCONTACT:
                    //获取是否进行中状态
                    AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(subTaskUpdateRequest.getTaskId());
                    subTaskUpdateRequest.setTaskStatus((Objects.nonNull(adSubTaskRecord) && Objects.nonNull(adSubTaskRecord.getTaskStatus())) ? adSubTaskRecord.getTaskStatus() : null);
                    handleConfirmUnContact(subTaskUpdateRequest, DoctorAssistantCommonConstant.DEFAULT_DOCTOR_ASSISTANT_UC_USER_ID == adSubTaskRecord.getParentTaskId());
                    break;
                case OperatorConstant.CONFIRM_REVISITED:
                    subTaskUpdateRequest.setTaskStatus((Objects.nonNull(oldAdSubTaskRecord) && Objects.nonNull(oldAdSubTaskRecord.getTaskStatus())) ? oldAdSubTaskRecord.getTaskStatus() : null);
                    handleConfirmRevisited(subTaskUpdateRequest);
                default:
                    break;
            }
        } finally {
            redisTemplate.delete(key);
        }
    }

    /**
     * 质检策略校验
     */
    private Boolean verificationQualityInspection(SubTaskUpdateRequest subTaskUpdateRequest, AdSubTaskRecord oldAdSubTaskRecord) {
        log.info("质检结果校验开始~~~");
        Integer behavior = subTaskUpdateRequest.getOperatorEnum();
        WorkOrderInspectionEnum workOrderInspectionEnum = null;
        Long ucUserId = 0L;
        CureReserveInfoResponse cureReserveInfoResponse = null;
        if (Objects.equals(0L, oldAdSubTaskRecord.getParentTaskId())) {
            // 点击医生的按钮
            if (Objects.nonNull(behavior)) {
                workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(UserUtil.getRole()), Long.valueOf(AccountTypeEnum.DOCTOR.getValue()), behavior);
            }
            ucUserId = Long.valueOf(oldAdSubTaskRecord.getBusinessId());
        } else {
            // 点击患者的按钮
            if (Objects.nonNull(behavior)) {
                workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(UserUtil.getRole()), Long.valueOf(AccountTypeEnum.PATIENT.getValue()), behavior);
            }
            List<String> reserveIdStr = Arrays.asList(oldAdSubTaskRecord.getBusinessId().split(","));
            cureReserveInfoResponse = cureFeignPlus.baseDetail(Long.valueOf(reserveIdStr.get(0)));
            ucUserId = cureReserveInfoResponse.getUcPatientId();
        }
        // 检测
        if (Objects.nonNull(workOrderInspectionEnum) && ObjectUtil.notEqual(0L, ucUserId)) {
            QualityTraceDetectionVO qualityTraceDetectionVO = workOrderService.queryQualityTraceDetection(oldAdSubTaskRecord.getWorkOrderId(),
                    subTaskUpdateRequest.getTaskId(), workOrderInspectionEnum.getValue(), ucUserId);
            return qualityTraceDetectionVO.getIfCanFinish();
        }
        return Boolean.FALSE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCompleteSubTask(List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        switch (completeSubTaskListRequest.get(0).getOperatorEnum()) {
            case OperatorConstant.CONFIRM_FOLLOWUP_TIME:
                completeReserveSubTaskStatus(completeSubTaskListRequest);
                break;
            case OperatorConstant.CONFIRM_AWARENESS:
            default:
                break;
        }
    }

    @Override
    public List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryList(Long workOrderId) {
        try {
            //根据工单查询父子代办
            List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .eq(AdSubTaskRecord::getWorkOrderId, workOrderId)
                    .eq(AdSubTaskRecord::getDelFlag, 0)
            );
            if (CollectionUtils.isEmpty(adSubTaskRecords)) {
                return Collections.emptyList();
            }

            //拼装医生、患者子工单
            return buildWorkOrderSubTaskList(adSubTaskRecords);
        } catch (Exception e) {
            log.error("获取复诊提醒工单列表失败：{} error:{}", workOrderId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SubTaskRecordVO> getSubTaskRecordVOList(Long workOrderId) {
        if (Objects.isNull(workOrderId)) {
            return Lists.newArrayList();
        }
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId).eq(AdSubTaskRecord::getDelFlag, DelFlagEnum.NO.getValue())
        );
        WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        if (CollectionUtils.isEmpty(adSubTaskRecords) || Objects.isNull(workOrderDTO)) {
            return Lists.newArrayList();
        }
        //String operatorName = Optional.ofNullable(ucUserFacade.selectByUcUserId(workOrderDTO.getBelongUserId()).getData()).map(BsUserInfoVO::getUserName).orElse(CharSequenceUtil.EMPTY);
        HealthExtraInfo extraInfo = JSON.parseObject(workOrderDTO.getExtraInfo(), HealthExtraInfo.class);
        SimpleUcUserVO simpleUcUserVO = ucUserFacade.getSimpleUcUserInfoByEprId(extraInfo.getErpSn()).getData();
        String operatorName = Optional.ofNullable(simpleUcUserVO).map(SimpleUcUserVO::getRealName).orElse(CharSequenceUtil.EMPTY);
        List<SubTaskRecordVO> recordVOList = Lists.newArrayList();
        // 默认时间
        LocalDateTime defaultDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        List<Long> reserveIds = new ArrayList<>();
        adSubTaskRecords.forEach(adSubTaskRecord -> {
            for (String s : adSubTaskRecord.getBusinessId().split(",")) {
                reserveIds.add(Long.parseLong(s));
            }
        });
        Map<Long, CureReserveInfoResponse> map = cureFeignPlus.baseDetailToMap(reserveIds);
        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecords) {
            Long ucPatientId = null;
            Long ucDoctorId = null;
            String ucPatientName = null;
            String ucDoctorName = null;
            CureReserveInfoResponse cureReserveInfoResponse;
            if (Objects.equals(0L, adSubTaskRecord.getParentTaskId())) {
                // 点击医生的按钮
                ucDoctorId = Long.valueOf(adSubTaskRecord.getBusinessId());
                DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(ucDoctorId);
                ucDoctorName = doctorVO.getName();
            } else {
                // 点击患者的按钮
                List<String> reserveIdStr = Arrays.asList(adSubTaskRecord.getBusinessId().split(","));
                if (Objects.nonNull(map)) {
                    cureReserveInfoResponse = map.get(Long.valueOf(reserveIdStr.get(0)));
                    if (Objects.nonNull(cureReserveInfoResponse)) {
                        ucPatientId = cureReserveInfoResponse.getUcPatientId();
                        ucDoctorId = cureReserveInfoResponse.getUcDoctorId();
                        ucDoctorName = cureReserveInfoResponse.getDoctorName();
                        ucPatientName = cureReserveInfoResponse.getPatientName();
                    }
                }
            }
            SubTaskRecordVO subTaskRecordVO = SubTaskRecordVO.builder()
                    .id(adSubTaskRecord.getId())
                    .workOrderId(workOrderId)
                    .businessType(workOrderDTO.getBusinessType())
                    .businessTypeName(WorkOrderBusinessTypeEnum.getNameByCode(workOrderDTO.getBusinessType()))
                    .followBusinessType(Objects.equals(adSubTaskRecord.getParentTaskId(), IS_PARENT) ? WorkOrderSubTaskBusinessTypeEnum.DOCTOR_BUSINESS_TYPE.getCode() : WorkOrderSubTaskBusinessTypeEnum.PATIENT_BUSINESS_TYPE.getCode())
                    .followBusinessName(Objects.equals(adSubTaskRecord.getParentTaskId(), IS_PARENT) ? WorkOrderSubTaskBusinessTypeEnum.DOCTOR_BUSINESS_TYPE.getDescription() : WorkOrderSubTaskBusinessTypeEnum.PATIENT_BUSINESS_TYPE.getDescription())
                    .status(adSubTaskRecord.getTaskStatus())
                    .statusName(SubTaskStatusEnum.getByCode(adSubTaskRecord.getTaskStatus()).getDescription())
                    .operatorId(adSubTaskRecord.getOperatorId())
                    .operatorName(operatorName)
                    .ucPatientId(ucPatientId)
                    .ucPatientName(ucPatientName)
                    .ucDoctorId(ucDoctorId)
                    .ucDoctorName(ucDoctorName)
                    .createTime(workOrderDTO.getCreatedOn().isEqual(defaultDateTime) ? null : workOrderDTO.getCreatedOn())
                    .dealTime(workOrderDTO.getDealTime().isEqual(defaultDateTime) ? null : workOrderDTO.getDealTime())
                    .timeoutTime(workOrderDTO.getTimeoutTime().isEqual(defaultDateTime) ? null : workOrderDTO.getTimeoutTime())
                    .completeTime(adSubTaskRecord.getChangedAt().isEqual(defaultDateTime) ? null : adSubTaskRecord.getChangedAt())
                    .failureTime(adSubTaskRecord.getChangedAt().isEqual(defaultDateTime) ? null : adSubTaskRecord.getChangedAt())
                    .build();
            recordVOList.add(subTaskRecordVO);
        }
        //构建医院信息（单病种随访二期会实现）
//        buildHospitalForSubTaskRecord(recordVOList);
        return recordVOList;
    }

    @Override
    @Transactional
    public void dealSubTaskData() {
        log.info("复诊提醒1.3修复线上数据进入");
        LambdaQueryWrapper<AdSubTaskRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode());
        queryWrapper.eq(AdSubTaskRecord::getConditionStatus, "0-1-0");
        queryWrapper.ne(AdSubTaskRecord::getParentTaskId, 0);
        queryWrapper.eq(AdSubTaskRecord::getDelFlag, DelFlagEnum.NO.getValue());
        List<AdSubTaskRecord> list = adSubTaskRecordService.list(queryWrapper);
        log.info("dealSubTaskData-list:{}", JSONObject.toJSONString(list));
        if (CollectionUtil.isEmpty(list)) {
            log.info("dealSubTaskData-获取子待办数据为空");
            return;
        }
        List<Long> orderIdSet = list.stream().map(AdSubTaskRecord::getWorkOrderId).collect(Collectors.toList());
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setWorkOrderIdList(orderIdSet);
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> listResult = iWorkOrderCenterFeignClient.queryWorkOrder(workOrderInfoQueryReq);
        log.info("dealSubTaskData-获取工单数据listResult:{}", JSONObject.toJSONString(listResult));
        if (Objects.isNull(listResult) || CollectionUtil.isEmpty(listResult.getData())) {
            log.info("dealSubTaskData-获取工单数据listResult为空");
            return;
        }
        List<WorkOrderInfoRespDto> allOrderList = listResult.getData();
        List<WorkOrderInfoRespDto> noCompleteOrderList = allOrderList.stream().filter(x -> !WorkOrderStateTypeEnum.FINISHED.getCode().equals(x.getState()) && 400 != x.getState()).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(noCompleteOrderList)) {
            log.info("dealSubTaskData-获取未完成的工单数据为空");
            return;
        }
        List<Long> noCOmpleteOderIdList = noCompleteOrderList.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
        log.info("dealSubTaskData-获取未完成的工单数据noCOmpleteOderIdList:{}", JSONObject.toJSONString(noCOmpleteOderIdList));
        LambdaQueryWrapper<AdSubTaskRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(AdSubTaskRecord::getWorkOrderId, noCOmpleteOderIdList);
        lambdaQueryWrapper.eq(AdSubTaskRecord::getDelFlag, DelFlagEnum.NO.getValue());
        log.info("dealSubTaskData-根据符合工单获取子待办入参:{}", JSONObject.toJSONString(noCOmpleteOderIdList));
        List<AdSubTaskRecord> adSubTaskRecordList = adSubTaskRecordService.list(lambdaQueryWrapper);
        log.info("dealSubTaskData-根据符合工单获取子待办返参:{}", JSONObject.toJSONString(adSubTaskRecordList));
        if (CollectionUtil.isEmpty(adSubTaskRecordList)) {
            log.info("dealSubTaskData-根据符合工单获取子待办adSubTaskRecordList为空");
            return;
        }
        Map<Long, List<AdSubTaskRecord>> orderIdSubTaskMap = adSubTaskRecordList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        //符合条件的工单
        List<Long> orderIdList = new ArrayList<>();
        for (Long id : orderIdSubTaskMap.keySet()) {
            List<AdSubTaskRecord> adSubTaskRecords = orderIdSubTaskMap.get(id);
            long count = adSubTaskRecords.stream().filter(x -> SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus())).count();
            if (count == adSubTaskRecords.size()) {
                orderIdList.add(id);
            }
        }
        log.info("dealSubTaskData-获取工单完成的ID集合:{}", JSONObject.toJSONString(orderIdList));
        if (CollectionUtil.isNotEmpty(orderIdList)) {
            log.info("dealSubTaskData-发送mq，完成工单");
            for (Long id : orderIdList) {
                completeWorkOrder(id);
            }
        }
        log.info("复诊提醒1.3修复线上数据完成");
    }

    private List<WorkOrderSubTaskQueryListResponse> buildWorkOrderSubTaskList(List<AdSubTaskRecord> adSubTaskRecords) {
        //医生子工单获取医生id
        String ucDoctorStrId = adSubTaskRecords.stream()
                .filter(i -> Objects.equals(i.getParentTaskId(), IS_PARENT))
                .map(AdSubTaskRecord::getBusinessId)
                .findFirst()
                .orElse(null);
        Long ucDoctorId = Objects.isNull(ucDoctorStrId) ? null : Long.valueOf(ucDoctorStrId);

        DoctorVO doctorVO = null;
        String doctorDaGroupId = null;
        if (Objects.nonNull(ucDoctorId)) {
            doctorVO = doctorFeignPlus.selectByUcUserId(ucDoctorId);
            doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(ucDoctorId);
        }

        //患者子工单获取患者id
        List<Long> ucPatientIds = adSubTaskRecords.stream()
                .filter(i -> !Objects.equals(i.getParentTaskId(), IS_PARENT))
                .map(AdSubTaskRecord::getRemarks)
                .map(Long::valueOf)
                .collect(Collectors.toList());
        List<PatientVO> patientVOS = patientFeignPlus.selectByUcUserIdsPost(ucPatientIds);
        Map<Long, PatientVO> ucPatientMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, i -> i));

        //封装返回参数
        List<WorkOrderSubTaskQueryListResponse> returnList = new ArrayList<>();
        for (AdSubTaskRecord taskRecord : adSubTaskRecords) {
            WorkOrderSubTaskQueryListResponse response = new WorkOrderSubTaskQueryListResponse();
            response.setId(taskRecord.getId());
            response.setShowSubWorkId(taskRecord.getWorkOrderId() + "-" + taskRecord.getId());
            response.setWorkOrderId(taskRecord.getWorkOrderId());
            response.setBusinessType(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
            response.setConditionStatus(taskRecord.getConditionStatus());
            response.setParentTaskId(taskRecord.getParentTaskId());
            response.setOperatorId(taskRecord.getOperatorId());
            response.setOperatorRole(taskRecord.getOperatorRole());
            // 设置医生私聊群ID
            response.setAssistantDoctorGroupId(doctorDaGroupId);
            response.setChangedAt(taskRecord.getChangedAt());

            if (Objects.equals(taskRecord.getParentTaskId(), IS_PARENT)) {
                response.setFollowBusinessType(WorkOrderSubTaskBusinessTypeEnum.DOCTOR_BUSINESS_TYPE.getCode());
                response.setFollowBusinessName(WorkOrderSubTaskBusinessTypeEnum.DOCTOR_BUSINESS_TYPE.getDescription());
                response.setUcDoctorId(Long.parseLong(taskRecord.getBusinessId()));
                if (Objects.nonNull(doctorVO)) {
                    response.setReminder(doctorVO.getName());
                    response.setDoctorId(doctorVO.getId());
                }
            } else {
                response.setFollowBusinessType(WorkOrderSubTaskBusinessTypeEnum.PATIENT_BUSINESS_TYPE.getCode());
                response.setFollowBusinessName(WorkOrderSubTaskBusinessTypeEnum.PATIENT_BUSINESS_TYPE.getDescription());
                PatientVO patientVO = ucPatientMap.get(Long.valueOf(taskRecord.getRemarks()));
                if (Objects.nonNull(patientVO)) {
                    response.setReminder(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
                    response.setUcPatientId(patientVO.getUcUserId());
                    response.setPatientId(patientVO.getId());
                    response.setPatientName(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
                    PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(patientVO.getUcUserId(), ucDoctorId);
                    response.setAssistantPatientGroupId(groupInfo.getPrivateGroupId());
                    response.setDoctorPatientGroupId(groupInfo.getGroupId());
                }
                if (Objects.nonNull(doctorVO)) {
                    response.setUcDoctorId(doctorVO.getUcUserId());
                    response.setDoctorId(doctorVO.getId());
                }
            }
            returnList.add(response);
        }

        //构建医院信息
        buildHospitalForWorkOrderSubTask(returnList);
        return returnList;
    }

    private void buildHospitalForWorkOrderSubTask(List<WorkOrderSubTaskQueryListResponse> returnList) {
        try {
            if (CollectionUtils.isEmpty(returnList)){
                return;
            }
            List<Long> ucDoctorIds = returnList.stream().map(WorkOrderSubTaskQueryListResponse::getUcDoctorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(ucDoctorIds)){
                return;
            }
            Map<Long, FollowupHospitalConfigResponse> doctorHospitalConfigMap = workOrderService.getDoctorHospitalConfigMap(ucDoctorIds);
            for (WorkOrderSubTaskQueryListResponse item:returnList){
                if (item == null || item.getUcDoctorId() == null){
                    continue;
                }
                FollowupHospitalConfigResponse info = doctorHospitalConfigMap.get(item.getUcDoctorId());
                if (info != null) {
                    item.setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName())?info.getSystemName():hospitalDefaultName);
                    item.setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo())?info.getLogo():hospitalDefaultUrl);
                }else {
                    item.setHospitalFollowName(hospitalDefaultName);
                    item.setHospitalFollowUrl(hospitalDefaultUrl);
                }
            }
        }catch (Exception e){
            log.error("buildHospitalForWorkOrderSubTask构建互联网信息失败");
        }
    }


//    private void buildHospitalForSubTaskRecord(List<SubTaskRecordVO> returnList) {
//        if (CollectionUtils.isEmpty(returnList)){
//            return;
//        }
//        List<Long> ucDoctorIds = returnList.stream().map(SubTaskRecordVO::getUcDoctorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
//        if (CollectionUtils.isEmpty(ucDoctorIds)){
//            return;
//        }
//        Map<Long, FollowupHospitalConfigResponse> doctorHospitalConfigMap = workOrderService.getDoctorHospitalConfigMap(ucDoctorIds);
//        for (SubTaskRecordVO item:returnList){
//            if (item == null || item.getUcDoctorId() == null){
//                continue;
//            }
//            FollowupHospitalConfigResponse info = doctorHospitalConfigMap.get(item.getUcDoctorId());
//            if (info != null) {
//                item.setHospitalFollowName(info.getSystemName());
//                item.setHospitalFollowUrl(info.getLogo());
//            }
//        }
//    }

    private void handleConfirmAwareness(SubTaskUpdateRequest subTaskUpdateRequest) {
        subTaskUpdateRequest.setFinishFlag(SubTaskFinishFlagEnum.MANUAL.getCode());

        AdSubTaskRecord adSubTaskRecord = updateSubTaskStatus(subTaskUpdateRequest, OperatorConstant.CONFIRM_AWARENESS, SubTaskStatusEnum.FINISHED_STR.getCode(),
                String.format(OperatorContentConstant.CONFIRM_AWARENESS_FROM, DateUtil.formatDateTime(new Date()), subTaskUpdateRequest.getOperatorName()), StrUtil.EMPTY, false, false);

        // 处理医生确认已知晓时：1. 找到该该医生的其他父待办, 触发医生已知晓  2. 设置缓存 当产生该类型工单时 如果缓存中有值  直接触发调用医生已知晓 有效期到当天结束
        doHandleOtherDoctorConfirmTask(subTaskUpdateRequest, adSubTaskRecord);

        //工单日志发送，并判定是否自动完成
        sendWorkOrderProcess(subTaskUpdateRequest);
        if (super.checkIsCompleteTask(adSubTaskRecord.getWorkOrderId(), StrUtil.EMPTY)) {
            completeWorkOrder(adSubTaskRecord.getWorkOrderId());
        }
    }

    private void doHandleOtherDoctorConfirmTask(SubTaskUpdateRequest subTaskUpdateRequest, AdSubTaskRecord adSubTaskRecord) {
        // 处理医生确认已知晓时：1. 找到该该医生的其他父待办, 触发医生已知晓  2. 设置缓存 当产生该类型工单时 如果缓存中有值  直接触发调用医生已知晓 有效期到当天结束
        if (adSubTaskRecord.getParentTaskId() != 0) {
            log.info("【处理医生确认已知晓或未触达】 患者确认已知晓时 不需要处理 adSubTaskRecordId={}", adSubTaskRecord.getId());
        }
        // 查询该医生当天的待办 并且状态为未完成的
        log.info("【处理医生确认已知晓或未触达】 需要查询其他当天的待办并完成 adSubTaskRecordId={} subTaskUpdateRequest={}", adSubTaskRecord.getId(), subTaskUpdateRequest);

        // 24小时 配置文件    获取当前年月日 yyyyMMdd 的日期 String 类型
        String doctorConfirmSynKey = RedisKeyGenerator.genSubTaskDoctorConfirmSynKey(adSubTaskRecord.getBusinessId(), DateUtil.format(adSubTaskRecord.getCreatedAt(), "yyyyMMdd"));
        // 设置缓存
        if (redisTemplate.hasKey(doctorConfirmSynKey) == Boolean.FALSE) {
            subTaskUpdateRequest.setOperationTime(DateUtil.formatDateTime(new Date()));
            log.info("【处理医生确认已知晓或未触达】 未查询到缓存, 设置缓存 doctorConfirmSynKey={} seconds={}", doctorConfirmSynKey, doctorConfirmCacheExpireSeconds);
            redisTemplate.opsForValue().set(doctorConfirmSynKey, JSON.toJSONString(subTaskUpdateRequest), doctorConfirmCacheExpireSeconds, TimeUnit.SECONDS);
        }

        LocalDateTime createdAt = adSubTaskRecord.getCreatedAt();
        LocalDateTime beginOfDay = createdAt.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = createdAt.withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        // 获取当天的工单待办  该医生 未完成
        List<AdSubTaskRecord> toConfirmTasks = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .ne(AdSubTaskRecord::getId, adSubTaskRecord.getId())
                .eq(AdSubTaskRecord::getBusinessId, adSubTaskRecord.getBusinessId())
                .eq(AdSubTaskRecord::getParentTaskId, 0)
                .eq(AdSubTaskRecord::getFinishFlag, 0)
                .ge(AdSubTaskRecord::getCreatedAt, beginOfDay)
                .le(AdSubTaskRecord::getCreatedAt, endOfDay)
        );
        log.info("【处理医生确认已知晓或未触达】  查询到需要一起触发医生已知晓的待办 adSubTaskRecordId={}, toConfirmTasksIds={}", adSubTaskRecord.getId(), toConfirmTasks.stream().map(AdSubTaskRecord::getId).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(toConfirmTasks)) {
            log.info("【处理医生确认已知晓或未触达】 没有其他待办 adSubTaskRecordId={}", adSubTaskRecord.getId());
            return;
        }

        for (AdSubTaskRecord toConfirmTask : toConfirmTasks) {
            SubTaskUpdateRequest syncRequest = BeanUtil.copyProperties(subTaskUpdateRequest, SubTaskUpdateRequest.class);
            syncRequest.setTaskId(toConfirmTask.getId());
            syncRequest.setWorkOrderId(toConfirmTask.getWorkOrderId());
            syncRequest.setRemarks("健管确认已知晓时或未触发时 同步其他待办 originalTaskId=" + adSubTaskRecord.getId());
            try {
                updateSubTaskStatusByOperation(subTaskUpdateRequest, adSubTaskRecord, toConfirmTask, syncRequest, new Date());
            } catch (Exception e) {
                log.error("【处理医生确认已知晓或未触达】  触发医生已知晓处理失败 adSubTaskRecordId={}, toConfirmTask={}, syncRequest={}", adSubTaskRecord.getId(), toConfirmTask, syncRequest, e);
                throw new BusinessException("【处理医生确认已知晓或未触达】失败");
            }
        }
    }

    public void updateSubTaskStatusByOperation(SubTaskUpdateRequest subTaskUpdateRequest, AdSubTaskRecord adSubTaskRecord, AdSubTaskRecord toConfirmTask, SubTaskUpdateRequest syncRequest, Date now) {
        if (OperatorConstant.CONFIRM_AWARENESS == syncRequest.getOperatorEnum()) {
            updateSubTaskStatus(syncRequest, OperatorConstant.CONFIRM_AWARENESS, SubTaskStatusEnum.FINISHED_STR.getCode(),
                    String.format(OperatorContentConstant.CONFIRM_AWARENESS_FROM, DateUtil.formatDateTime(new Date()), subTaskUpdateRequest.getOperatorName()), StrUtil.EMPTY, false, false);
            log.info("【处理医生确认已知晓或未触达】 触发医生已知晓 adSubTaskRecordId={}, toConfirmTaskId={} 完成, syncRequest={}", adSubTaskRecord.getId(), toConfirmTask.getId(), syncRequest);
        }
        if (OperatorConstant.CONFIRM_UNCONTACT == syncRequest.getOperatorEnum()) {
            String content = String.format(OperatorContentConstant.CONFIRM_UNCONTACT_BD_JG_FROM, DateUtil.formatDateTime(now), subTaskUpdateRequest.getOperatorName(), AccountTypeEnum.DOCTOR.getDescription());
            updateSubTaskStatus(syncRequest, OperatorConstant.CONFIRM_UNCONTACT, SubTaskStatusEnum.FINISHED_STR.getCode(), content
                    , StrUtil.EMPTY, false, false);
        }
    }

    public void handleConfirmRevisited(SubTaskUpdateRequest subTaskUpdateRequest) {
        subTaskUpdateRequest.setFinishFlag(SubTaskFinishFlagEnum.MANUAL.getCode());

        AdSubTaskRecord adSubTaskRecord = updateSubTaskStatus(subTaskUpdateRequest, OperatorConstant.CONFIRM_REVISITED, SubTaskStatusEnum.FINISHED_STR.getCode(),
                String.format(OperatorContentConstant.CONFIRM_REVISITED_FROM, DateUtil.formatDateTime(new Date()), subTaskUpdateRequest.getOperatorName()), StrUtil.EMPTY, false, false);

        //工单日志发送，并判定是否自动完成
        sendWorkOrderProcess(subTaskUpdateRequest);
        if (super.checkIsCompleteTask(adSubTaskRecord.getWorkOrderId(), StrUtil.EMPTY)) {
            completeWorkOrder(adSubTaskRecord.getWorkOrderId());
        }
    }

    private void handleConfirmUnContact(SubTaskUpdateRequest subTaskUpdateRequest, Boolean isParent) {
        log.info("确认无法联系流程进入-isParent:{}", isParent);
        subTaskUpdateRequest.setFinishFlag(SubTaskFinishFlagEnum.MANUAL.getCode());

        String content;
        Date now = new Date();
        if (isParent) {
            //医生
            content = String.format(OperatorContentConstant.CONFIRM_UNCONTACT_BD_JG_FROM, DateUtil.formatDateTime(now), subTaskUpdateRequest.getOperatorName(), AccountTypeEnum.DOCTOR.getDescription());
        } else {
            //患者
            content = String.format(OperatorContentConstant.CONFIRM_UNCONTACT_BD_JG_FROM, DateUtil.formatDateTime(now), subTaskUpdateRequest.getOperatorName(), AccountTypeEnum.PATIENT.getDescription());
        }
        log.info("无法联系-子工单留痕-content:{}", content);
        AdSubTaskRecord adSubTaskRecord = updateSubTaskStatus(subTaskUpdateRequest, OperatorConstant.CONFIRM_UNCONTACT, SubTaskStatusEnum.FINISHED_STR.getCode(), content
                , StrUtil.EMPTY, false, false);

        // 处理医生确认未触达时：1. 找到该该医生的其他父待办, 触发医生已知晓  2. 设置缓存 当产生该类型工单时 如果缓存中有值  直接触发调用医生已知晓 有效期到当天结束
        doHandleOtherDoctorConfirmTask(subTaskUpdateRequest, adSubTaskRecord);

        //工单日志发送，并判定是否自动完成
        sendWorkOrderProcess(subTaskUpdateRequest);
        if (super.checkIsCompleteTask(adSubTaskRecord.getWorkOrderId(), StrUtil.EMPTY)) {
            completeWorkOrder(adSubTaskRecord.getWorkOrderId());
        }
    }

    private void completeReserveSubTaskStatus(List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        completeSubTaskListRequest.forEach(request -> {
            List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .eq(request.getTaskId() != null, AdSubTaskRecord::getId, request.getTaskId())
                    .apply(request.getBusinessId() != null, "FIND_IN_SET({0}, business_id) > 0", request.getBusinessId())
                    .ne(AdSubTaskRecord::getParentTaskId, IS_PARENT)
                    .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode())
                    .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode())
                    .eq(SubTaskFinishFlagEnum.MANUAL.getCode().equals(request.getFinishFlag()), AdSubTaskRecord::getBusinessType, AccountTypeEnum.isDoctorAssistant(UserUtil.getRole()) ? SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode() : SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode())
            );

            adSubTaskRecords.forEach(record -> processSubTaskRecord(request, record));
        });
    }

    private void processSubTaskRecord(CompleteSubTaskRequest request, AdSubTaskRecord record) {
        SubTaskUpdateRequest updateRequest = BeanUtil.toBean(request, SubTaskUpdateRequest.class);
        updateRequest.setTaskStatus(record.getTaskStatus());
        updateRequest.setTaskId(record.getId());
        updateRequest.setOperatorName(getOperatorName());
        updateRequest.setOperatorUcUserId(UserUtil.getUserId());

        ReservedConfirmV2Request reservedConfirmV2Request = JSONObject.parseObject(request.getExtendedFields(), ReservedConfirmV2Request.class);
        String operatorContent = buildContent(updateRequest, reservedConfirmV2Request, false);
        String parentOperatorContent = !SubTaskFinishFlagEnum.AUTO.getCode().equals(request.getFinishFlag()) && YesNoEnum.isYes(reservedConfirmV2Request.getIsBatch()) ? buildContent(updateRequest, reservedConfirmV2Request, true) : StrUtil.EMPTY;

        boolean hasParentContent = StrUtil.isNotEmpty(parentOperatorContent);
        AdSubTaskRecord adSubTaskRecord = updateSubTaskStatus(updateRequest, OperatorConstant.CONFIRM_FOLLOWUP_TIME, SubTaskStatusEnum.FINISHED_STR.getCode(), operatorContent, parentOperatorContent, hasParentContent, false);
        //工单日志发送，并判定是否自动完成
        sendWorkOrderProcessTitle(updateRequest, request, record, hasParentContent);
        if (super.checkIsCompleteTask(adSubTaskRecord.getWorkOrderId(), hasParentContent ? StrUtil.EMPTY : OperatorContentConstant.COMPLETE_MARK_CURE_RESERVE_ORDER)) {
            completeWorkOrder(adSubTaskRecord.getWorkOrderId());
        }
    }

    private void sendWorkOrderProcessTitle(SubTaskUpdateRequest updateRequest, CompleteSubTaskRequest request, AdSubTaskRecord record, boolean hasParentContent) {
        //已修改
        updateRequest.setSubTaskBusinessData(request.getExtendedFields());
        String hasParentSendKey = String.format(OperatorContentConstant.OPERATOR_CONTENT_HAS_PARENT_KEY, record.getParentTaskId());
        updateRequest.setSubTaskBusinessType(record.getBusinessType());
        //是否批量更新
        if (hasParentContent && !redisUtil.hasKey(hasParentSendKey)) {
            //构造父类
            SubTaskUpdateRequest animal = BeanUtil.toBean(updateRequest, SubTaskUpdateRequest.class);
            animal.setTaskId(record.getParentTaskId());
            redisUtil.setIfAbsent(hasParentSendKey, animal, 60);
            sendWorkOrderProcess(animal);
        }
        sendWorkOrderProcess(updateRequest);
    }

    private String getOperatorName() {
        if (AccountTypeEnum.isDoctorAssistant(UserUtil.getRole())) {
            return workOrderEventParent.getDoctorAssistantInfo(UserUtil.getUserId()).getRealName();
        } else if (AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            Result<BsUserInfoVO> bsUserInfoResult = ucUserFacade.selectByUcUserId(UserUtil.getUserId());
            Assert.isTrue(bsUserInfoResult.isSuccess() && bsUserInfoResult.getData() != null, () -> new BusinessException("获取销售信息失败"));
            BsUserInfoVO bsUserInfoEntity = bsUserInfoResult.getData();
            return bsUserInfoEntity.getUserName();
        }
        return "";
    }

    private void reversedConfirmBatch(SubTaskUpdateRequest subTaskUpdateRequest) {
        Ensure.that(subTaskUpdateRequest.getSubTaskBusinessData()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        List<ReservedConfirmV2Request> cureReserveConfirmListRequest = new ArrayList<>();
        AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(subTaskUpdateRequest.getTaskId());
        ReservedConfirmV2Request reservedConfirmV2Request = JSONObject.parseObject(subTaskUpdateRequest.getSubTaskBusinessData(), ReservedConfirmV2Request.class);
        reservedConfirmV2Request.setReserveEntry(subTaskUpdateRequest.getReserveEntry());
        reservedConfirmV2Request.setModifyReserveDateFlag(subTaskUpdateRequest.getModifyReserveDateFlag());

        if (IS_PARENT.equals(adSubTaskRecord.getParentTaskId())) {
            handleParentTask(adSubTaskRecord, reservedConfirmV2Request, cureReserveConfirmListRequest);
        } else {
            handleChildrenTask(adSubTaskRecord, reservedConfirmV2Request, cureReserveConfirmListRequest);
        }
        cureFeignPlus.reversedConfirmBatch(cureReserveConfirmListRequest);
    }

    private void handleParentTask(AdSubTaskRecord adSubTaskRecord, ReservedConfirmV2Request reservedConfirmV2Request, List<ReservedConfirmV2Request> cureReserveConfirmListRequest) {
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper()
                .selectList(Wrappers.<AdSubTaskRecord>lambdaQuery().eq(AdSubTaskRecord::getParentTaskId, adSubTaskRecord.getId())
                        .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode())
                        .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode()));

        if (CollectionUtil.isEmpty(adSubTaskRecords)) {
            throw new BusinessException("子待办已全部完成, 不支持批量修改");
        }
        for (AdSubTaskRecord subTaskRecord : adSubTaskRecords) {
            buildReversedConfirmRequest(subTaskRecord, reservedConfirmV2Request, cureReserveConfirmListRequest, YesNoEnum.YES.getValue());
        }
    }

    private void handleChildrenTask(AdSubTaskRecord adSubTaskRecord, ReservedConfirmV2Request reservedConfirmV2Request, List<ReservedConfirmV2Request> cureReserveConfirmListRequest) {
        buildReversedConfirmRequest(adSubTaskRecord, reservedConfirmV2Request, cureReserveConfirmListRequest, YesNoEnum.NO.getValue());
    }

    private void buildReversedConfirmRequest(AdSubTaskRecord adSubTaskRecord, ReservedConfirmV2Request reservedConfirmV2Request, List<ReservedConfirmV2Request> cureReserveConfirmListRequest, Integer isBatch) {
        for (String reserveId : adSubTaskRecord.getBusinessId().split(StrUtil.COMMA)) {
            ReservedConfirmV2Request request = BeanUtil.toBean(reservedConfirmV2Request, ReservedConfirmV2Request.class);
            request.setTaskId(adSubTaskRecord.getId());
            request.setIsBatch(isBatch);
            request.setConfirmed(false);
            request.setReserveId(Long.valueOf(reserveId));
            request.setFinishFlag(SubTaskFinishFlagEnum.MANUAL.getCode());
            request.setModifyReserveDateFlag(reservedConfirmV2Request.getModifyReserveDateFlag());
            request.setReserveEntry(reservedConfirmV2Request.getReserveEntry());
            cureReserveConfirmListRequest.add(request);
        }
    }

    private String buildContent(SubTaskUpdateRequest subTaskUpdateRequest, ReservedConfirmV2Request reservedConfirmV2Request, boolean isBatch) {
        String content = reservedConfirmV2Request.getIsCancel()
                ? (isBatch ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_BATCH_NO_NEED_FROM : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_NO_NEED_FROM)
                : (isBatch ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_BATCH_UPDATE_FROM : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_UPDATE_FROM);

        String revisitTime = "";
        if (Objects.nonNull(reservedConfirmV2Request.getReserveDate())) {
            // 自定义日期格式，包括年、月、日和上午/下午
            revisitTime = DateUtil.format(reservedConfirmV2Request.getReserveDate(), DateTimeFormatter.ofPattern(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_FORMAT, Locale.CHINA));
            // 获取周几的中文表示（注意，如果这个为空，那就不需要进行转换）
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(reservedConfirmV2Request.getReserveDate());
            // 获取星期几，1=周日, 2=周一, ..., 7=周六
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
            String weekDay = weekDays[dayOfWeek]; // 获取对应的中文表示
            revisitTime += " " + weekDay; // 添加周几
        }
        return String.format(content, DateUtil.formatDateTime(new Date()), subTaskUpdateRequest.getOperatorName(),
                revisitTime, // 无需复诊的情况下，这个也不会被填充进去（只有两个%s的空格）
                YesNoEnum.isYes(reservedConfirmV2Request.getReserveDateDetail()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_MORNING : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_AFTERNOON,
                YesNoEnum.isYes(reservedConfirmV2Request.getRevisitType()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_ONLINE : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_OFFLINE);
    }

    public AdSubTaskRecord updateSubTaskStatus(SubTaskUpdateRequest subTaskUpdateRequest, Integer operationPosition, Integer taskStatus, String operatorContent, String parentOperatorContent, boolean isUpdateParentTask, boolean isUpdateChildrenTask) {
        AdSubTaskRecord oldAdSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(subTaskUpdateRequest.getTaskId());

        if (oldAdSubTaskRecord == null) {
            throw new BusinessException("待办查询异常,未查询到待办信息");
        }
        if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(oldAdSubTaskRecord.getTaskStatus()) || SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(oldAdSubTaskRecord.getTaskStatus())) {
            throw new BusinessException("待办已完成, 不需要重复更新 TaskId:" + oldAdSubTaskRecord.getId());
        }

        String newConditionStatus = SubTaskStatusEnum.isFinished(taskStatus) ? super.updateConditionStatus(oldAdSubTaskRecord.getConditionStatus(), operationPosition) : oldAdSubTaskRecord.getConditionStatus();
        AdSubTaskRecord newAdSubTaskRecord = super.updateSubTaskById(oldAdSubTaskRecord, newConditionStatus, taskStatus, subTaskUpdateRequest.getFinishFlag(), parentOperatorContent,
                isUpdateParentTask, isUpdateChildrenTask, subTaskUpdateRequest.getOperatorEnum(), subTaskUpdateRequest);

        AdSubTaskRecordLog adSubTaskRecordLog = null;
        if (SubTaskStatusEnum.isFinished(taskStatus)) {
            log.info("待办【{}】状态变更 {}  -》 {}", subTaskUpdateRequest.getTaskId(), oldAdSubTaskRecord.getConditionStatus(), newConditionStatus);
            adSubTaskRecordLog = adSubTaskRecordLogService.insertOperateLog(oldAdSubTaskRecord.getId(), oldAdSubTaskRecord.getConditionStatus(), newConditionStatus, operatorContent, subTaskUpdateRequest.getUcUserId(), subTaskUpdateRequest.getRole());
        }

        try {
            // 这里需要做一个判断，对医生子待办批量修改复诊日期后，患者子待办是自动完成，不是手动完成
            Boolean traceFlag = Boolean.FALSE;
            if (isUpdateParentTask && SubTaskStatusEnum.isFinished(taskStatus) && !IS_PARENT.equals(newAdSubTaskRecord.getParentTaskId())) {
                traceFlag = Boolean.TRUE;
            }
            if (traceFlag) {
                // 创建子待办埋点（自动完成）
                eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                        SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_AUTO_COMPLETE_EVENT,
                        Collections.singletonList(newAdSubTaskRecord),
                        Collections.singletonList(adSubTaskRecordLog),
                        null,
                        financeFeignPlus,
                        workOrderCenterFeignPlus,
                        workOrderQualityProofService,
                        cureFeignPlus,
                        imFeignPro,
                        imRemotePlus,
                        subTaskUpdateRequest.getUcUserId(),
                        subTaskUpdateRequest.getRole()));
            } else {
                // 创建子待办埋点（子待办已完成[手动完成]）
                eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                        SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_COMPLETE_EVENT,
                        Collections.singletonList(newAdSubTaskRecord),
                        Collections.singletonList(adSubTaskRecordLog),
                        subTaskUpdateRequest.getOperatorEnum(),
                        financeFeignPlus,
                        workOrderCenterFeignPlus,
                        workOrderQualityProofService,
                        cureFeignPlus,
                        imFeignPro,
                        imRemotePlus,
                        subTaskUpdateRequest.getUcUserId(),
                        subTaskUpdateRequest.getRole()));
            }
            // 创建处理痕迹埋点
            eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(Collections.singletonList(newAdSubTaskRecord),
                    subTaskUpdateRequest.getOperatorEnum(), cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, subTaskUpdateRequest.getUcUserId(),
                    subTaskUpdateRequest.getRole(), LocalDateTime.now()));
        } catch (Exception e) {
            log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
        }
        return newAdSubTaskRecord;
    }

    private void sendWorkOrderProcess(SubTaskUpdateRequest subTaskUpdateRequest) {
        FollowUpReminderSubTaskMqMsg followUpReminderSubTaskMqMsg = new FollowUpReminderSubTaskMqMsg();
        BeanUtils.copyProperties(subTaskUpdateRequest, followUpReminderSubTaskMqMsg);
        mqMessageHandler.sendMsg(followProcessTopic, null, followUpReminderSubTaskMqMsg);
    }

    private void buildChildrenTask(List<AdSubTaskRecord> childrenTask, Map<Long, List<String>> recordLog, ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse) {
        List<ReserveSubTaskRecordResponse> reserveSubTaskRecordListResponse = new ArrayList<>();

        CureReserveOrderNewRequest cureReserveOrderNewRequest = new CureReserveOrderNewRequest().setIdList(childrenTask.stream().map(AdSubTaskRecord::getBusinessId).flatMap(businessId -> Arrays.stream(businessId.split(StrUtil.COMMA))).map(String::trim).map(Long::parseLong).distinct().collect(Collectors.toList()));
        List<CureReserveInfoResponse> cureList = cureFeignPlus.baseDetailList(cureReserveOrderNewRequest);

        if (CollectionUtil.isEmpty(cureList)) {
            log.error("查询预约单信息为空, taskIds:{}", childrenTask.stream().map(AdSubTaskRecord::getId).distinct().collect(Collectors.toList()));
            throw new BusinessException("查询预约单信息为空");
        }
        List<String> cureIdList = cureList.stream()
                .filter(cureReserveInfoResponse -> cureReserveInfoResponse.getReserveId() != null)
                .map(cureReserveInfoResponse -> String.valueOf(cureReserveInfoResponse.getReserveId()))
                .distinct()
                .collect(Collectors.toList());
        Map<String, String> sourceDisplayContentMap = buildSourceDisplayContent(cureIdList);

        Map<Long, CureReserveInfoResponse> reverseMap = cureList.stream().collect(Collectors.toMap(CureReserveInfoResponse::getReserveId, i -> i, (k1, k2) -> k2));
        for (AdSubTaskRecord adSubTaskRecord : childrenTask) {
            ReserveSubTaskRecordResponse reserveSubTaskRecordResponse = new ReserveSubTaskRecordResponse();
            CureReserveInfoResponse cureReserveInfoResponse = reverseMap.get(Long.valueOf(adSubTaskRecord.getBusinessId().split(StrUtil.COMMA)[0]));

            if (cureReserveInfoResponse != null) {
                reserveSubTaskRecordResponse = BeanUtil.toBean(cureReserveInfoResponse, ReserveSubTaskRecordResponse.class);

            }
            if (Objects.nonNull(reserveSubTaskRecordResponse.getUcPatientId())) {
                PatientVO patientVO = workOrderEventParent.getPatientInfoByUcId(reserveSubTaskRecordResponse.getUcPatientId());
                reserveSubTaskRecordResponse.setPatientName(workOrderEventParent.getPatientName(patientVO));
            }
            reserveSubTaskRecordResponse.setBusinessId(adSubTaskRecord.getBusinessId());
            reserveSubTaskRecordResponse.setTaskId(adSubTaskRecord.getId());
            reserveSubTaskRecordResponse.setTaskStatus(adSubTaskRecord.getTaskStatus());
            reserveSubTaskRecordResponse.setOperatorContent(recordLog.getOrDefault(adSubTaskRecord.getId(), null));
            buildGroupId(reserveSubTaskRecordResponse, cureList.get(0).getUcDoctorId());
            //埋点查询获取bd、健管的预约单来源显示
            if (!sourceDisplayContentMap.isEmpty()
                    && Objects.nonNull(cureReserveInfoResponse)
                    && Objects.nonNull(cureReserveInfoResponse.getReserveId())
                    && Objects.nonNull(sourceDisplayContentMap.get(cureReserveInfoResponse.getReserveId().toString()))) {
                reserveSubTaskRecordResponse.setSourceDisplayContent(sourceDisplayContentMap.get(cureReserveInfoResponse.getReserveId().toString()));
            }
            reserveSubTaskRecordListResponse.add(reserveSubTaskRecordResponse);
        }
        reserveSubTaskQueryListResponse.setDoctorId(cureList.get(0).getDoctorId());
        reserveSubTaskQueryListResponse.setUcDoctorId(cureList.get(0).getUcDoctorId());
        reserveSubTaskQueryListResponse.setDoctorName(cureList.get(0).getDoctorName());
        reserveSubTaskQueryListResponse.setDoctorGroupId(imRemotePlus.getPatientGroupChatIdByGroupType(null, reserveSubTaskQueryListResponse.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()).getDoctorGroupId());
        reserveSubTaskQueryListResponse.setReserveSubTaskRecordResponse(reserveSubTaskRecordListResponse);
    }

    private void buildGroupId(ReserveSubTaskRecordResponse reserveSubTaskRecordResponse, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(reserveSubTaskRecordResponse.getUcPatientId(), ucDoctorId);
        if (response != null && response.isSuccess()) {
            reserveSubTaskRecordResponse.setThirdGroupId(response.getData().getGroupId());
            reserveSubTaskRecordResponse.setPrivateGroupId(response.getData().getPrivateGroupId());
        }
    }

    private void buildParentTask(AdSubTaskRecord parentTask, Map<Long, List<String>> recordLog, ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse) {
        reserveSubTaskQueryListResponse.setTaskId(parentTask.getId());
        reserveSubTaskQueryListResponse.setTaskStatus(parentTask.getTaskStatus());
        reserveSubTaskQueryListResponse.setOperatorContent(recordLog.getOrDefault(parentTask.getId(), null));

        AdSubTaskExtraContentDTO adSubTaskExtraContentDTO = JSONObject.parseObject(parentTask.getExtra(), AdSubTaskExtraContentDTO.class);
        if (adSubTaskExtraContentDTO != null) {
            reserveSubTaskQueryListResponse.setMorningContent(adSubTaskExtraContentDTO.getMorningContent());
            reserveSubTaskQueryListResponse.setAfternoonContent(adSubTaskExtraContentDTO.getAfternoonContent());

        }
    }

    private Map<Long, List<String>> searchRecordLog(List<AdSubTaskRecord> adSubTaskRecords) {
        List<Long> adSubTaskRecordIds = adSubTaskRecords.stream().map(AdSubTaskRecord::getId).collect(Collectors.toList());
        List<AdSubTaskRecordLog> adSubTaskRecordLogs = adSubTaskRecordLogService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecordLog>lambdaQuery()
                .in(AdSubTaskRecordLog::getTaskRecordId, adSubTaskRecordIds));

        return adSubTaskRecordLogs.stream().collect(Collectors.groupingBy(AdSubTaskRecordLog::getTaskRecordId, Collectors.mapping(AdSubTaskRecordLog::getOperatorContent, Collectors.toList())));
    }

    private Map<String, String> buildSourceDisplayContent(List<String> cureIdList) {
        if (CollectionUtils.isEmpty(cureIdList)) {
            return new HashMap<>();
        }
        // 1.根据类型查询埋点信息
        BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
        request.setEventType(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_ACTION_RECORD);
        request.setBusinessIds(cureIdList);
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(request);
        //过滤数据，类型为RESERVE_ENTRY_UPDATE_TO_CONFIRM的，如果前后日期相同则去除（患者确认场景）
        filterPatientConfirm(businessEventRecordList);
        if (CollectionUtils.isEmpty(businessEventRecordList)) {
            return new HashMap<>();
        }

        //转为map类型，后一个覆盖前一个
        Map<String, BusinessEventRecordResponse> businessEventRecordMap = businessEventRecordList.stream()
                .collect(Collectors.toMap(
                        BusinessEventRecordResponse::getBusinessId,
                        businessEventRecordResponse -> businessEventRecordResponse,
                        (existing, replacement) -> replacement
                ));

        // 2.构建返回话术
        Map<String, String> returnMap = new HashMap<>();
        for (Map.Entry<String, BusinessEventRecordResponse> entry : businessEventRecordMap.entrySet()) {
            String businessId = entry.getKey();
            BusinessEventRecordResponse record = entry.getValue();
            CureReserveActionRecordInfo cureReserveActionRecordInfo = JSON.parseObject(record.getEventContent(), CureReserveActionRecordInfo.class);
            if (Objects.isNull(record.getEventUserType())
                    || Objects.isNull(cureReserveActionRecordInfo)
                    || Objects.isNull(cureReserveActionRecordInfo.getModifyReserveDateFlag())
                    || Objects.isNull(cureReserveActionRecordInfo.getReserveEntryEnum())) {
                continue;
            }
            //操作人
            Integer eventUserType = record.getEventUserType();
            //行为值
            Integer reserveEntryValue = buildReserveEntryValue(cureReserveActionRecordInfo.getReserveEntryEnum());
            //是否默认
            Integer modifyReserveDateFlag = cureReserveActionRecordInfo.getModifyReserveDateFlag();

            //配置获取文案
            String key = eventUserType + "-" + reserveEntryValue + "-" + modifyReserveDateFlag;
            String sourceDisplayContent = getSourceDisplayMap(key);
            returnMap.put(businessId, sourceDisplayContent);
        }
        return returnMap;
    }

    private Integer buildReserveEntryValue(ReserveEntryEnum reserveEntryEnum){
        // 根据行为赋值【1】-开方 【2、3】-补充诊疗记录 【11-17】-修改
        List<ReserveEntryEnum> recomList = Arrays.asList(ReserveEntryEnum.RESERVE_ENTRY_ADD_PRESCRIPTION);
        List<ReserveEntryEnum> supplementList = Arrays.asList(ReserveEntryEnum.RESERVE_ENTRY_ADD_SUPPLEMENT_CARD,ReserveEntryEnum.RESERVE_ENTRY_ADD_SUPPLEMENT);
        List<ReserveEntryEnum> updateList = Arrays.asList(ReserveEntryEnum.RESERVE_ENTRY_UPDATE_REMIND,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_SUPPLEMENT,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_APPOINTMENT,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_TRACE,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_UNCONFIRM,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_SELF,
                ReserveEntryEnum.RESERVE_ENTRY_UPDATE_TO_CONFIRM);
        if (recomList.contains(reserveEntryEnum)){
            return 1;
        }else if (supplementList.contains(reserveEntryEnum)){
            return 2;
        }else if (updateList.contains(reserveEntryEnum)){
            return 3;
        }else {
            return null;
        }
    }

    // 构建 sourceDisplayMap
    private String getSourceDisplayMap(String key) {
        Map<String, String> sourceDisplayMap = new HashMap<>();
        String[] entries = sourceDisplayContents.split(",");
        for (String entry : entries) {
            String[] keyValue = entry.split(":");
            if (keyValue.length == 2) {
                sourceDisplayMap.put(keyValue[0], keyValue[1]);
            }
        }
        log.info("构建复诊提醒操作字段枚举值：{} key:{}", sourceDisplayMap, key);
        if (sourceDisplayMap.isEmpty()) {
            return null;
        }
        String msg = sourceDisplayMap.get(key);
        if (Objects.isNull(msg)) {
            return null;
        }
        return msg;
    }

    private void filterPatientConfirm(List<BusinessEventRecordResponse> businessEventRecordList) {
        if (CollectionUtils.isEmpty(businessEventRecordList)) {
            return;
        }
        businessEventRecordList.removeIf(recordResponse -> {
            CureReserveActionRecordInfo cureReserveActionRecordInfo = JSON.parseObject(recordResponse.getEventContent(), CureReserveActionRecordInfo.class);
            if (Objects.isNull(cureReserveActionRecordInfo) || Objects.isNull(cureReserveActionRecordInfo.getReserveEntryEnum())) {
                // 删除该记录
                return true;
            }
            if (!Objects.equals(cureReserveActionRecordInfo.getReserveEntryEnum(), ReserveEntryEnum.RESERVE_ENTRY_UPDATE_TO_CONFIRM)) {
                // 保留该记录
                return false;
            }
            // 比较是否是患者确认或修改
            CureReserveActionRecordInfo.CureReserveInfo beforeUpdateCureReserveInfo = cureReserveActionRecordInfo.getBeforeUpdateCureReserveInfo();
            CureReserveActionRecordInfo.CureReserveInfo cureReserveInfo = cureReserveActionRecordInfo.getCureReserveInfo();
            if (Objects.isNull(beforeUpdateCureReserveInfo) || Objects.isNull(cureReserveInfo)) {
                // 删除该记录
                return true;
            }
            // 如果日期、时段、方式都没变，说明是确认，排除数据
            return Objects.equals(beforeUpdateCureReserveInfo.getReserveDate(), cureReserveInfo.getReserveDate())
                    && Objects.equals(beforeUpdateCureReserveInfo.getReserveDateDetail(), cureReserveInfo.getReserveDateDetail())
                    && Objects.equals(beforeUpdateCureReserveInfo.getReserveType(), cureReserveInfo.getReserveType());
        });
    }

}
