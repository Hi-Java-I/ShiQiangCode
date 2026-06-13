package com.drstrong.health.assistant.mq.service.Impl.reminder;

import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.ReminderInvalidEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 复诊提醒失效事件
 */
@Slf4j
@Component("reminderInvalidEventDeal")
public class ReminderInvalidEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ReminderInvalidEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ReminderInvalidEventMqMsg.class);
        ReminderInvalidEventReq reminderInvalidEventReq = new ReminderInvalidEventReq();
        reminderInvalidEventReq.setInvalidType(eventMqMsg.getInvalidType());
        reminderInvalidEventReq.setPrescriptionId(eventMqMsg.getPrescriptionId());
        reminderInvalidEventReq.setUcPatientId(eventMqMsg.getUcPatientId());
        reminderInvalidEventReq.setUcDoctorId(eventMqMsg.getUcDoctorId());
        reminderInvalidEventReq.setMedicationEndTime(eventMqMsg.getMedicationEndTime());
        reminderInvalidEventReq.setEventName(WorkOrderEventConstant.REMINDER_INVALID_EVENT);
        reminderInvalidEventReq.setRequestId(IdWorker.getId());
        return (JSONObject) JSONObject.toJSON(reminderInvalidEventReq);
    }
}
