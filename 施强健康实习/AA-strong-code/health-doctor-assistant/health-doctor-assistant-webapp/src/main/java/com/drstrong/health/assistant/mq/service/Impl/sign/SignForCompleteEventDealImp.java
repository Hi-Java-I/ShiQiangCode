package com.drstrong.health.assistant.mq.service.Impl.sign;

import cn.strong.letao.work.order.model.request.invalid.SignForInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.SignForCompleteMqMsg;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 签收工单-自动完成事件
 */
@Slf4j
@Component("signForInvalidEventDeal")
public class SignForCompleteEventDealImp extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        SignForCompleteMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SignForCompleteMqMsg.class);
        log.info("invoke dealEventRequest msg:{} ", JSONObject.toJSONString(msg));
        SignForInvalidEventReq req = buildBaseEventInfo(request, SignForInvalidEventReq.class);
        req.setSerialNumber(msg.getRecomSn());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setUcPatientId(msg.getUcPatientId());
        req.setAssistantStatus(Boolean.TRUE);
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

}
