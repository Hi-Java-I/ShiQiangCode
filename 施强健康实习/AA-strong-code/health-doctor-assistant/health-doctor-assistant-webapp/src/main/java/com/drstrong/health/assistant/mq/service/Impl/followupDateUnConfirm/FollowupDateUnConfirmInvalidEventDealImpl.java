package com.drstrong.health.assistant.mq.service.Impl.followupDateUnConfirm;


import cn.strong.letao.work.order.model.request.invalid.DaFollowInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmInvalidMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊日期-未确认工单失效事件
 */
@Slf4j
@Component(FOLLOWUP_DATE_UNCONFIRM_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class FollowupDateUnConfirmInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowupDateDisagreeOrUnConfirmInvalidMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), FollowupDateDisagreeOrUnConfirmInvalidMqMsg.class);
        DaFollowInvalidEventReq req = new DaFollowInvalidEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setUcPatientId(msg.getUcPatientId());
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

}
