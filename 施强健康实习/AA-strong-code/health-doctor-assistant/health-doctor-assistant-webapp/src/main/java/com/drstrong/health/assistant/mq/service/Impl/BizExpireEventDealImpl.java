package com.drstrong.health.assistant.mq.service.Impl;

import cn.strong.letao.work.order.model.request.order.BizExpireReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.workOrder.business.BizExpireWorkOrderMqMsg;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.BIZ_EXPIRE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 过期事件
 */
@Slf4j
@Component(BIZ_EXPIRE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class BizExpireEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        BizExpireWorkOrderMqMsg bizExpireWorkOrderMqMsg = new ObjectMapper().convertValue(request.getRequest(), BizExpireWorkOrderMqMsg.class);
        BizExpireReq req = buildBaseEventInfo(request, BizExpireReq.class);
        req.setWorkOrderId(bizExpireWorkOrderMqMsg.getWorkOrderId());
        req.setReason(bizExpireWorkOrderMqMsg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

}
