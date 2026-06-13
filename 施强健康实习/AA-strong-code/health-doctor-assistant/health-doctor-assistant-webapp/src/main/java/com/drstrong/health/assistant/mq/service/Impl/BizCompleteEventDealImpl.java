package com.drstrong.health.assistant.mq.service.Impl;

import cn.strong.letao.work.order.model.request.complete.BizCompleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.BIZ_COMPLETE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 业务完成事件 构建处理器
 */
@Slf4j
@Component(BIZ_COMPLETE_EVENT+WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class BizCompleteEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new ObjectMapper().convertValue(request.getRequest(), BizCompleteWorkOrderMqMsg.class);
        BizCompleteEventReq req = buildBaseEventInfo(request,BizCompleteEventReq.class);
        req.setUcPatientId(bizCompleteWorkOrderMqMsg.getUcPatientId());
        req.setUcDoctorId(bizCompleteWorkOrderMqMsg.getUcDoctorId());
        req.setType(bizCompleteWorkOrderMqMsg.getWorkOrderType());
        req.setBusinessType(bizCompleteWorkOrderMqMsg.getWorkOrderBusinessType());
        req.setCompleteType(bizCompleteWorkOrderMqMsg.getCompleteType());
        req.setProcessTitle(bizCompleteWorkOrderMqMsg.getProcessTitle());
        req.setReason(bizCompleteWorkOrderMqMsg.getReason());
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
