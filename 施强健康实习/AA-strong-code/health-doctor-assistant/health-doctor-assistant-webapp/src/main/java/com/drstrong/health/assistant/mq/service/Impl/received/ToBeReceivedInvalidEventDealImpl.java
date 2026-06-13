package com.drstrong.health.assistant.mq.service.Impl.received;

import cn.strong.letao.work.order.model.request.invalid.ToBeReceivedInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.ToBeReceivedInvalidEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 待接诊失效事件
 */
@Slf4j
@Component("toBeReceivedInvalidEventDeal")
public class ToBeReceivedInvalidEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ToBeReceivedInvalidEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ToBeReceivedInvalidEventMqMsg.class);
        ToBeReceivedInvalidEventReq receivedInvalidEventReq = new ToBeReceivedInvalidEventReq();
        receivedInvalidEventReq.setUcPatientId(eventMqMsg.getUcPatientId());
        receivedInvalidEventReq.setUcDoctorId(eventMqMsg.getUcDoctorId());
        receivedInvalidEventReq.setEventName(WorkOrderEventConstant.TOBE_RECEIVED_INVALID_EVENT);
        receivedInvalidEventReq.setTenantId(DockingConstant.TENANT_ID);
        receivedInvalidEventReq.setRequestId(IdWorker.getId());
        receivedInvalidEventReq.setReason(eventMqMsg.getReason());
        return (JSONObject) JSONObject.toJSON(receivedInvalidEventReq);
    }
}
