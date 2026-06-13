package com.drstrong.health.assistant.mq.service.Impl.effectiveness;

import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.invalid.EffectivenessInvalidEventReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.ReminderInvalidEventMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessCompleteMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessInvalidMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊提醒失效事件
 */
@Slf4j
@Component(WorkOrderEventConst.EFFECTIVENESS_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectivenessInvalidEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        EffectivenessInvalidMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), EffectivenessInvalidMqMsg.class);
        EffectivenessInvalidEventReq reminderInvalidEventReq = new EffectivenessInvalidEventReq();
        reminderInvalidEventReq.setUcPatientId(eventMqMsg.getUcPatientId());
        reminderInvalidEventReq.setUcDoctorId(eventMqMsg.getUcDoctorId());
        reminderInvalidEventReq.setPatientMedicationScheduleId(eventMqMsg.getPatientMedicationScheduleId());
        reminderInvalidEventReq.setEventName(WorkOrderEventConst.EFFECTIVENESS_INVALID_EVENT);
        reminderInvalidEventReq.setRequestId(IdWorker.getId());
        return (JSONObject) JSONObject.toJSON(reminderInvalidEventReq);
    }
}
