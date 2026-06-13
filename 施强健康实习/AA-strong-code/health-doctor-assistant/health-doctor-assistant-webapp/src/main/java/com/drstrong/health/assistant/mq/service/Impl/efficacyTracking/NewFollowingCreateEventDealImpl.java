package com.drstrong.health.assistant.mq.service.Impl.efficacyTracking;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import cn.strong.letao.work.order.model.request.create.FollowingEventReq;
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
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.EFFECTIVENESS_TRACK_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 疗效跟踪(待跟进)事件
 */
@Slf4j
@Component(EFFECTIVENESS_TRACK_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class NewFollowingCreateEventDealImpl implements IDealEventStrategy {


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
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        healthExtraInfo.setFollowingTimes(eventMqMsg.getFollowingTimes());
        healthExtraInfo.setPatientMedicationScheduleId(eventMqMsg.getMedicationScheduleId().toString());
        healthExtraInfo.setIcon(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        healthExtraInfo.setDoctorPatientGroupId(eventMqMsg.getDoctorPatientGroupId());
        healthExtraInfo.setAssistantPatientGroupId(eventMqMsg.getAssistantPatientGroupId());
        healthExtraInfo.setWorkOrderTask(DoctorAssistantConstant.NEW_FOLLOWING_WORK_ORDER_TASK_DESC);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, workOrderEventParent.getPatientName(patientVO)));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setFollowUpPlanCardId(eventMqMsg.getBadFollowUpPlanCardId());
        healthExtraInfo.setSerialNumber(eventMqMsg.getSerialNumber());

        DaFollowCreateEventReq daFollowCreateEventReq = new DaFollowCreateEventReq();
        daFollowCreateEventReq.setExtraInfo(healthExtraInfo);
        daFollowCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        daFollowCreateEventReq.setTitle(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getName());
        daFollowCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        daFollowCreateEventReq.setEventName(WorkOrderEventConstant.EFFECTIVENESS_TRACK_CREATE_EVENT);
        daFollowCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        daFollowCreateEventReq.setRequestId(requestId);
        return (JSONObject) JSONObject.toJSON(daFollowCreateEventReq);
    }
}
