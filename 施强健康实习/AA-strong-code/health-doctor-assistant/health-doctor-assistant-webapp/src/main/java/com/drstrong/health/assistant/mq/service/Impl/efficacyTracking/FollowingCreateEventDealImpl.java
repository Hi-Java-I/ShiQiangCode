package com.drstrong.health.assistant.mq.service.Impl.efficacyTracking;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.FollowingEventReq;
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
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

/**
 * 疗效跟踪(待跟进)事件
 */
@Slf4j
@Component("followingCreateEventDeal")
public class FollowingCreateEventDealImpl implements IDealEventStrategy {


    @Autowired
    private WorkOrderEventParent workOrderEventParent;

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
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcId(eventMqMsg.getUcDoctorId());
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
        Integer times = Integer.valueOf(split[2]);
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(followUpPlanId ,times));
        healthExtraInfo.setDoctorPatientGroupId(eventMqMsg.getDoctorPatientGroupId());
        healthExtraInfo.setAssistantPatientGroupId(eventMqMsg.getAssistantPatientGroupId());
        healthExtraInfo.setFollUpPlanId(followUpPlanId);
        healthExtraInfo.setFollUpPlanIds(Arrays.asList(followUpPlanId));
        healthExtraInfo.setFollowingTimes(times);
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        healthExtraInfo.setFollowUpPlanFlowId(followUpPlanFlowId);
        FollowingEventReq followingEventReq = new FollowingEventReq();
        followingEventReq.setExtraInfo(healthExtraInfo);
        followingEventReq.setCreateType(eventMqMsg.getCreateType());
        followingEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        followingEventReq.setTitle("疗效跟踪(待跟进)");
        followingEventReq.setSource(WorkOrderSource.USER.getCode());
        followingEventReq.setEventName(WorkOrderEventConstant.FOLLOWING_CREATE_EVENT);
        followingEventReq.setTenantId(DockingConstant.TENANT_ID);
        followingEventReq.setRequestId(requestId);
        return (JSONObject) JSONObject.toJSON(followingEventReq);
    }

    private String buildWorkOrderTask(Long followUpPlanId, Integer times) {
        return String.format(DoctorAssistantConstant.FOLLOWING_WORK_ORDER_TASK_DESC, followUpPlanId, times);
    }
}
