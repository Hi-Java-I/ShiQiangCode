package com.drstrong.health.assistant.mq.service.Impl.orderRegister;

import cn.strong.letao.work.order.model.request.invalid.OrderRegisterInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.CureReserveMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/29
 */
@Slf4j
@Component("orderRegisterInvalidEventDeal")
public class OrderRegisterInvalidEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        OrderRegisterInvalidEventReq req = new OrderRegisterInvalidEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        CureReserveMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), CureReserveMqMsg.class);
        req.setOrderNumber(msg.getReserveSn());
        return (JSONObject) JSONObject.toJSON(req);
    }

}
