package com.drstrong.health.assistant.mq.service.Impl.followupDateUnConfirm;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmCreateMqMsg;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊预约未确认工单创建事件
 */
@Slf4j
@Component(FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class FollowupDateUnConfirmCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowupDateDisagreeOrUnConfirmCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), FollowupDateDisagreeOrUnConfirmCreateMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.FOLLOWUP_DATE_UN_CONFIRM.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(FollowupDateDisagreeOrUnConfirmCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        DoctorVO doctorVO = fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT_WORK_ORDER_TASK, AccountTypeEnum.getDescriptionByValue(msg.getAccountType())));
        // 提醒人
        healthExtraInfo.setReminder(buildReminder(msg.getAccountType(), doctorVO, patientVO));
        healthExtraInfo.setReminderType(msg.getAccountType());
        healthExtraInfo.setCureReserveId(msg.getCureReserveId());
        healthExtraInfo.setChatSummaryId(msg.getChatSummaryId());
        healthExtraInfo.setIsComplaint(msg.getIsComplaint());
        return healthExtraInfo;
    }

    private String buildReminder(Integer reminderType, DoctorVO doctorVO, PatientVO patientVO) {
        if (AccountTypeEnum.isDoctor(reminderType)) {
            return doctorVO.getName();
        }
        if (AccountTypeEnum.isPatient(reminderType)) {
            return patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        }
        return "";
    }

}
