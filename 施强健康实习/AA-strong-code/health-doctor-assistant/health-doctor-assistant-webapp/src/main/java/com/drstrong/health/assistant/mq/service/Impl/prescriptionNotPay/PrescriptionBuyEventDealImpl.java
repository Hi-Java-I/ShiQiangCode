package com.drstrong.health.assistant.mq.service.Impl.prescriptionNotPay;

import cn.strong.letao.work.order.model.request.invalid.OrderStatusChangeEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/26
 */
@Slf4j
@Component("prescriptionBuyEventDeal")
public class PrescriptionBuyEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RecomStatusJudgeMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RecomStatusJudgeMqMsg.class);
        OrderStatusChangeEventReq req = new OrderStatusChangeEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setPrescriptionId(msg.getRecomId());
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

}
