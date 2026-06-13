package com.drstrong.health.assistant.mq.service.Impl.consultReservation;

import cn.strong.letao.work.order.model.request.complete.PhoneConsultCompleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.ConsultConfirmedCompleteEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;


@Slf4j
@Component(WorkOrderEventConstant.PHONE_CONSULT_COMPLETE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PhoneConsultCompleteEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ConsultConfirmedCompleteEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ConsultConfirmedCompleteEventMqMsg.class);
        PhoneConsultCompleteEventReq req = new PhoneConsultCompleteEventReq();
        req.setUcPatientId(eventMqMsg.getUcPatientId());
        req.setUcDoctorId(eventMqMsg.getUcDoctorId());
        req.setEventName(WorkOrderEventConstant.PHONE_CONSULT_COMPLETE_EVENT);
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setCureConsultId(eventMqMsg.getConsultId());
        return (JSONObject) JSONObject.toJSON(req);
    }
}
