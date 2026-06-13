package com.drstrong.health.assistant.mq.service.Impl.efficacyTracking;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.FollowingPushEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanFlowVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 疗效跟踪(待推送)事件
 */
@Slf4j
@Component("followingPushCreateEventDeal")
public class FollowingPushCreateEventDealImpl implements IDealEventStrategy {


    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowupPlanToBeConfirmedMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), FollowupPlanToBeConfirmedMqMsg.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        long requestId = IdWorker.getId();
        healthExtraInfo.setRequestId(requestId);
        healthExtraInfo.setUcPatientId(eventMqMsg.getUcPatientId());
        PatientVO patientVO = workOrderEventParent.getPatientInfoByUcId(eventMqMsg.getUcPatientId());
        healthExtraInfo.setPatientId(patientVO.getId());
        healthExtraInfo.setUcPatientName(workOrderEventParent.getPatientName(patientVO));
        healthExtraInfo.setIcon(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, workOrderEventParent.getPatientName(patientVO)));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        //remark 三位组成 1 计划 id 2 流程 id 3 第几次 随访流程
        String[] split = eventMqMsg.getRemark().split(",");
        Long followUpPlanId = Long.valueOf(split[0]);
        Long followUpPlanFlowId = Long.valueOf(split[1]);
        Integer times = Optional.ofNullable(workOrderEventParent.getTimes(followUpPlanId, followUpPlanFlowId)).orElse(Integer.valueOf(split[2]));
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(followUpPlanId ,times));
        healthExtraInfo.setDoctorPatientGroupId(eventMqMsg.getDoctorPatientGroupId());
        healthExtraInfo.setAssistantPatientGroupId(eventMqMsg.getAssistantPatientGroupId());
        healthExtraInfo.setFollUpPlanId(followUpPlanId);
        healthExtraInfo.setFollowingTimes(times);
        healthExtraInfo.setUcDoctorId(eventMqMsg.getUcDoctorId());
        healthExtraInfo.setDoctorId(eventMqMsg.getDoctorId());
        healthExtraInfo.setUcDoctorName(eventMqMsg.getUcDoctorName());
        healthExtraInfo.setFollowUpPlanFlowId(followUpPlanFlowId);
        FollowingPushEventReq followingPushEventReq = new FollowingPushEventReq();
        followingPushEventReq.setExtraInfo(healthExtraInfo);
        followingPushEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        followingPushEventReq.setTitle("疗效跟踪(待推送)");
        followingPushEventReq.setSource(WorkOrderSource.USER.getCode());
        followingPushEventReq.setEventName(WorkOrderEventConstant.FOLLOWING_PUSH_CREATE_EVENT);
        followingPushEventReq.setTenantId(DockingConstant.TENANT_ID);
        followingPushEventReq.setRequestId(requestId);
        return (JSONObject) JSONObject.toJSON(followingPushEventReq);
    }

    private String buildWorkOrderTask(Long followUpPlanId, Integer times) {
        return String.format(DoctorAssistantConstant.FOLLOWING_PUSH_WORK_ORDER_TASK_DESC, followUpPlanId, times);
    }

}
