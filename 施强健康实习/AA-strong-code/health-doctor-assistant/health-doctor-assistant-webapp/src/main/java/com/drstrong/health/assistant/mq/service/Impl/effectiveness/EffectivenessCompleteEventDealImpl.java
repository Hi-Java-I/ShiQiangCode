package com.drstrong.health.assistant.mq.service.Impl.effectiveness;

import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.complete.EffectivenessCompleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessCompleteMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 新疗效判定工单自动完成事件
 */
@Slf4j
@Component(WorkOrderEventConst.EFFECTIVENESS_COMPLETE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectivenessCompleteEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        EffectivenessCompleteMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), EffectivenessCompleteMqMsg.class);
        EffectivenessCompleteEventReq reminderInvalidEventReq = new EffectivenessCompleteEventReq();
        reminderInvalidEventReq.setUcPatientId(eventMqMsg.getUcPatientId());
        reminderInvalidEventReq.setUcDoctorId(eventMqMsg.getUcDoctorId());
        reminderInvalidEventReq.setPrescriptionId(eventMqMsg.getPrescriptionId());
        reminderInvalidEventReq.setEventName(WorkOrderEventConst.EFFECTIVENESS_COMPLETE_EVENT);
        reminderInvalidEventReq.setRequestId(IdWorker.getId());
        reminderInvalidEventReq.setReason(eventMqMsg.getReason());
        return (JSONObject) JSONObject.toJSON(reminderInvalidEventReq);
    }
}
