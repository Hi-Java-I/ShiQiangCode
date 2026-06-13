package com.drstrong.health.assistant.mq.service.Impl.sign;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.create.SignForCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.SignForInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.mq.SignForInvalidEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SIGN_FOR_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;
/**
 * 签收工单-失效事件
 * @see com.drstrong.health.assistant.service.impl.WorkOrderServiceImpl#createSignWorkOrder(java.util.Date, java.util.Date)
 */
/*@Slf4j
@Component(SIGN_FOR_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SignForInvalidEventDealImp extends BaseWorkOrderEventDeal implements IDealEventStrategy {
    @Autowired
    private WorkOrderEventParent workOrderEventParent;
    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        SignForInvalidEventMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SignForInvalidEventMqMsg.class);
        SignForInvalidEventReq req = buildBaseEventInfo(request,SignForInvalidEventReq.class);
        if (msg.getUcPatientId() == null && msg.getPatientId()!=null){
            msg.setUcPatientId(workOrderEventParent.getPatientInfoById(msg.getPatientId()).getUcUserId());
        }
        if (msg.getUcDoctorId() == null && msg.getDoctorId()!=null){
            msg.setUcDoctorId(workOrderEventParent.getDoctorInfoById(msg.getDoctorId()).getUcUserId());
        }
        req.setSerialNumber(msg.getSerialNumber());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setUcPatientId(msg.getUcPatientId());
        return (JSONObject) JSONObject.toJSON(req);
    }

}*/
