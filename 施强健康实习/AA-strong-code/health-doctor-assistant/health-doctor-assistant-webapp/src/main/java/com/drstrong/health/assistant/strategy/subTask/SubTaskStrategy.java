package com.drstrong.health.assistant.strategy.subTask;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.enums.SubTaskStatusEnum;
import com.drstrong.health.assistant.enums.SubWorkOrderEventTypeEnum;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.request.eventTrace.SubWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.WorkOrderProcessTraceEvent;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.IAdSubTaskRecordLogService;
import com.drstrong.health.assistant.service.IAdSubTaskRecordService;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.service.WorkOrderQualityProofService;
import com.drstrong.health.assistant.service.eventTrace.SubWorkOrderTraceEventFactory;
import com.drstrong.health.assistant.service.eventTrace.WorkOrderProcessTraceEventFactory;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.WorkOrderAutoCompleteMqMsg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
@Slf4j
public abstract class SubTaskStrategy {

    private final static Long IS_PARENT = 0L;

    @Resource
    private IAdSubTaskRecordService adSubTaskRecordService;

    @Resource
    private IAdSubTaskRecordLogService adSubTaskRecordLogService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private CureFeignPlus cureFeignPlus;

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
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Autowired
    private RedisUtils redisUtil;

    @Value("${rocketmq.doctor.assistant.autoComplete.topic}")
    private String autoCompleteTopic;

    @Value("${rocketmq.doctor.assistant.autoComplete.seconds:1}")
    private long autoCompleteSeconds;

    public abstract SubTaskBusinessTypeEnum getSubTaskBusinessTypeEnum();

    public abstract ReserveSubTaskQueryListResponse reserveSubTaskQueryList(Long workOrderId);

    public abstract void handleSubTask(SubTaskUpdateRequest subTaskUpdateRequest);

    public void batchCompleteSubTask(List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        log.info("暂无操作 completeSubTaskListRequest:{}", completeSubTaskListRequest);
    }


    public AdSubTaskRecord updateSubTaskById(AdSubTaskRecord oldAdSubTaskRecord, String conditionStatus, Integer taskStatus, Integer finishFlag, String parentOperatorContent,
                                             boolean isUpdateParentTask, boolean isUpdateChildrenTask, Integer operatorEnum, SubTaskUpdateRequest subTaskUpdateRequest) {
        AdSubTaskRecord newAdSubTaskRecord = BeanUtil.toBean(oldAdSubTaskRecord, AdSubTaskRecord.class);
        newAdSubTaskRecord.setConditionStatus(conditionStatus);
        newAdSubTaskRecord.setTaskStatus(taskStatus);
        newAdSubTaskRecord.setFinishFlag(Optional.ofNullable(finishFlag).orElse(0));
        newAdSubTaskRecord.setChangedBy(subTaskUpdateRequest.getUcUserId());
        newAdSubTaskRecord.setChangedAt(LocalDateTime.now());
        if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(taskStatus)) {
            newAdSubTaskRecord.setOperatorId(subTaskUpdateRequest.getUcUserId());
            newAdSubTaskRecord.setOperatorRole(subTaskUpdateRequest.getRole());
        }

        if (StrUtil.isNotEmpty(newAdSubTaskRecord.getRemarks())) {
            newAdSubTaskRecord.setRemarks(subTaskUpdateRequest.getRemarks());
        }

        adSubTaskRecordService.getBaseMapper().updateById(newAdSubTaskRecord);
        if (isUpdateParentTask && SubTaskStatusEnum.isFinished(taskStatus) && !IS_PARENT.equals(newAdSubTaskRecord.getParentTaskId())) {
            reverseUpdateParentStatus(oldAdSubTaskRecord.getParentTaskId(), finishFlag, conditionStatus, parentOperatorContent, operatorEnum);
        }

        if (isUpdateChildrenTask) {
            updateChildrenTask(oldAdSubTaskRecord.getParentTaskId(), finishFlag, conditionStatus, operatorEnum);
        }
        return newAdSubTaskRecord;
    }

    public void updateChildrenTask(Long parentTaskId, Integer finishFlag, String conditionStatus, Integer operatorEnum) {
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getParentTaskId, parentTaskId)
                .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode())
                .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode()));

        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecords) {

            adSubTaskRecord.setConditionStatus(conditionStatus);
            adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
            adSubTaskRecord.setFinishFlag(Optional.ofNullable(finishFlag).orElse(0));
            adSubTaskRecord.setChangedBy(UserUtil.getUserId());
            adSubTaskRecord.setChangedAt(LocalDateTime.now());

        }
        adSubTaskRecordService.updateBatchById(adSubTaskRecords);
        try {
            // 创建子待办埋点（子待办已完成[手动完成]）
            eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                    SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_COMPLETE_EVENT,
                    adSubTaskRecords,
                    null,
                    operatorEnum,
                    financeFeignPlus,
                    workOrderCenterFeignPlus,
                    workOrderQualityProofService,
                    cureFeignPlus,
                    imFeignPro,
                    imRemotePlus,
                    UserUtil.getUserId(),
                    UserUtil.getRole()
            ));
            // 创建处理痕迹埋点
            eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(adSubTaskRecords, operatorEnum, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, UserUtil.getUserId(), UserUtil.getRole(), LocalDateTime.now()));
        } catch (Exception e) {
            log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
        }
        log.info("子待办全部完成 parentTaskId:{}", parentTaskId);
    }

    public void reverseUpdateParentStatus(Long parentTaskId, Integer finishFlag, String conditionStatus, String parentOperatorContent, Integer operatorEnum) {
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getParentTaskId, parentTaskId).ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode()).ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode()));

        if (adSubTaskRecords.isEmpty()) {

            AdSubTaskRecord subTaskRecord = adSubTaskRecordService.getById(parentTaskId);
            subTaskRecord.setConditionStatus(conditionStatus);
            subTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
            subTaskRecord.setFinishFlag(Optional.ofNullable(finishFlag).orElse(0));
            subTaskRecord.setChangedBy(UserUtil.getUserId());
            subTaskRecord.setChangedAt(LocalDateTime.now());
            adSubTaskRecordService.updateById(subTaskRecord);
            log.info("子待办全部完成, 更新父待办状态 parentTaskId:{}", parentTaskId);
            AdSubTaskRecordLog adSubTaskRecordLog = null;
            if (StrUtil.isNotEmpty(parentOperatorContent)) {
                adSubTaskRecordLog = adSubTaskRecordLogService.insertOperateLog(parentTaskId, subTaskRecord.getConditionStatus(), conditionStatus, parentOperatorContent, UserUtil.getUserId(), UserUtil.getRole());
            }
            try {
                // 创建子待办埋点（子待办已完成[手动完成]）
                eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                        SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_COMPLETE_EVENT,
                        Collections.singletonList(subTaskRecord),
                        Collections.singletonList(adSubTaskRecordLog),
                        operatorEnum,
                        financeFeignPlus,
                        workOrderCenterFeignPlus,
                        workOrderQualityProofService,
                        cureFeignPlus,
                        imFeignPro,
                        imRemotePlus,
                        UserUtil.getUserId(),
                        UserUtil.getRole()
                ));
                // 创建处理痕迹埋点
                eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(Collections.singletonList(subTaskRecord), operatorEnum, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, UserUtil.getUserId(), UserUtil.getRole(), LocalDateTime.now()));
            } catch (Exception e) {
                log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
            }
        }
    }

    public String updateConditionStatus(String conditionStatus, Integer operationPosition) {
        log.info("updateConditionStatus-conditionStatus-before:{}",conditionStatus);
        conditionStatus = conditionStatus + DockingConstant.ZERO_SPLICE;
        // 在新增一次（多了一个确认已复诊按钮，防止其他地方用到了ZERO_SPLICE）
        conditionStatus = conditionStatus + DockingConstant.ZERO_SPLICE;
        log.info("updateConditionStatus-conditionStatus-after:{}",conditionStatus);
        String[] statusArray = conditionStatus.split(StrUtil.DASHED);
        for (int pos : new int[]{operationPosition}) {
            if (pos < statusArray.length && YesNoEnum.NO.getValue().toString().equals(statusArray[pos])) {
                statusArray[pos] = YesNoEnum.YES.getValue().toString();
            }
        }
        return String.join(StrUtil.DASHED, statusArray);
    }

    public List<AdSubTaskRecordResponse> getTaskIdByBusinessId(String businessId, boolean isParent, String subTaskBusinessType) {
        List<AdSubTaskRecordResponse> adSubTaskRecordList = new ArrayList<AdSubTaskRecordResponse>();
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .like(AdSubTaskRecord::getBusinessId, businessId)
                .eq(AdSubTaskRecord::getBusinessType, subTaskBusinessType)
                .eq(!isParent, AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.DOING_STR.getCode()));
        if (CollUtil.isNotEmpty(adSubTaskRecords)) {
            if (isParent) {
                AdSubTaskRecord subTaskRecord = adSubTaskRecordService.getBaseMapper().selectOne(Wrappers.<AdSubTaskRecord>lambdaQuery()
                        .eq(AdSubTaskRecord::getId, adSubTaskRecords.get(0).getParentTaskId())
                        .eq(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.DOING_STR.getCode()));
                if (subTaskRecord != null) {
                    adSubTaskRecordList.add(BeanUtil.toBean(subTaskRecord, AdSubTaskRecordResponse.class));
                }
            } else {
                adSubTaskRecordList = adSubTaskRecords.stream().map(o -> BeanUtil.toBean(o, AdSubTaskRecordResponse.class)).collect(Collectors.toList());
            }
        }
        return adSubTaskRecordList;
    }

    public void updateStatusSubTaskByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(taskStatus).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(subTaskBusinessType).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        adSubTaskRecordService.update(Wrappers.<AdSubTaskRecord>lambdaUpdate()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId).eq(AdSubTaskRecord::getBusinessType, subTaskBusinessType)
                .set(AdSubTaskRecord::getTaskStatus, taskStatus));
    }

    public void updateSubTaskStatusByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(taskStatus).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(subTaskBusinessType).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        adSubTaskRecordService.update(Wrappers.<AdSubTaskRecord>lambdaUpdate()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId).eq(AdSubTaskRecord::getBusinessType, subTaskBusinessType)
                        .eq(AdSubTaskRecord::getTaskStatus,0)
                .set(AdSubTaskRecord::getTaskStatus, taskStatus));
    }


    public void completeWorkOrder(Long workOrderId) {
        // 自动完成工单(BD\DA)
        WorkOrderAutoCompleteMqMsg workOrderAutoCompleteMqMsg = new WorkOrderAutoCompleteMqMsg();
        workOrderAutoCompleteMqMsg.setWorkOrderId(workOrderId);
        mqMessageHandler.sendMsg(autoCompleteTopic, null, workOrderAutoCompleteMqMsg);
    }

    public boolean checkIsCompleteTask(Long workOrderId, String completeMark) {
        log.info("完成工单校验  workOrderId:{}, completeMark:{}", workOrderId, completeMark);
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId));
//        AdSubTaskRecord parentSubTaskRecord = adSubTaskRecords.stream().filter(o -> IS_PARENT.equals(o.getParentTaskId())).collect(Collectors.toList()).get(0);
//        List<AdSubTaskRecord> childrenSubTaskRecordList = adSubTaskRecords.stream().filter(o -> !IS_PARENT.equals(o.getParentTaskId()) && !SubTaskStatusEnum.isFinished(o.getTaskStatus())).collect(Collectors.toList());
//        return ((completeMark.isEmpty() && adSubTaskRecords.stream().allMatch(o -> SubTaskStatusEnum.isFinished(o.getTaskStatus()))) || (completeMark(completeMark,parentSubTaskRecord.getConditionStatus())) && childrenSubTaskRecordList.isEmpty());
        return adSubTaskRecords.stream().allMatch(o -> SubTaskStatusEnum.isFinished(o.getTaskStatus()));
    }

    public abstract List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryList(Long workOrderId);


    public abstract void dealSubTaskData();

    public abstract List<SubTaskRecordVO> getSubTaskRecordVOList(Long workOrderId);
}
