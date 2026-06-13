package com.drstrong.health.assistant.mq.service.Impl.refund;

import cn.strong.letao.work.order.model.request.invalid.FollowUpEndEventReq;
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
@Component("followUpEndEventDeal")
public class FollowUpEndEventDealImpl implements IDealEventStrategy {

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
        FollowUpEndEventReq req = new FollowUpEndEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setSerialNumber(msg.getRecomSerialNumber());
        // TODO 当单中台添加参数
        return (JSONObject) JSONObject.toJSON(req);
    }

}