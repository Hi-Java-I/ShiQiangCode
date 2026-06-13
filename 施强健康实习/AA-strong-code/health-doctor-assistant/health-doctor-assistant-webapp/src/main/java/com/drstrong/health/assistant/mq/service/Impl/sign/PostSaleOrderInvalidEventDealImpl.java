package com.drstrong.health.assistant.mq.service.Impl.sign;

import cn.strong.letao.work.order.model.request.invalid.RefundInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.PostsaleOrderInvalidEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.REFUND_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 签收工单-售后取消失效
 */
@Component(REFUND_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
@Slf4j
public class PostSaleOrderInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {


    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PostsaleOrderInvalidEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), PostsaleOrderInvalidEventMqMsg.class);
        RefundInvalidEventReq refundInvalidEventReq = new RefundInvalidEventReq();
        refundInvalidEventReq.setEventName(request.getEventName());
        refundInvalidEventReq.setTenantId(DockingConstant.TENANT_ID);
        refundInvalidEventReq.setSerialNumber(eventMqMsg.getSerialNumber());
        refundInvalidEventReq.setRequestId(IdWorker.getId());
        return (JSONObject) JSONObject.toJSON(refundInvalidEventReq);
    }
}
