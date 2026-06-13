package com.drstrong.health.assistant.mq.service.Impl.efficacyTracking;

import cn.strong.letao.work.order.model.request.invalid.FollowingPushCompletedEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.mq.FollowingPushCompletedEventReqMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.FOLLOWING_PUSH_COMPLETED_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

@Slf4j
@Component(FOLLOWING_PUSH_COMPLETED_EVENT+WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class FollowingPushCompletedEventDealImpl implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowingPushCompletedEventReqMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), FollowingPushCompletedEventReqMqMsg.class);
        FollowingPushCompletedEventReq req = new FollowingPushCompletedEventReq();
        req.setFollUpPlanId(eventMqMsg.getFollUpPlanId());
        req.setEventName(request.getEventName());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setFollowingTimes(workOrderEventParent.getTimes(eventMqMsg.getFollUpPlanId(),eventMqMsg.getFollUpPlanFlowId()));
        req.setReason(eventMqMsg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }
}
