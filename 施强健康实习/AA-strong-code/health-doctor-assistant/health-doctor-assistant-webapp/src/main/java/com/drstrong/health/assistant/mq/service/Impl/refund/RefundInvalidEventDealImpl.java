package com.drstrong.health.assistant.mq.service.Impl.refund;

import cn.strong.letao.work.order.model.request.invalid.RefundInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.RefundToConfirmMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/12/5
 */
@Slf4j
@Deprecated()
//@Component("refundInvalidEventDeal")
public class RefundInvalidEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RefundToConfirmMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RefundToConfirmMqMsg.class);
        RefundInvalidEventReq req = new RefundInvalidEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setSerialNumber(msg.getRecomSerialNumber());
        req.setAfterSaleNumber(msg.getPostsaleSn());
        req.setFollUpPlanId(msg.getFollUpPlanId());
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

}