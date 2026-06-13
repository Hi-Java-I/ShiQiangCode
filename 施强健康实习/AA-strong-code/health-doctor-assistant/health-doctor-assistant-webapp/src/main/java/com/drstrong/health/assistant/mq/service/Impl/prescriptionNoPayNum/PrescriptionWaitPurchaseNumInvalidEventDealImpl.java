package com.drstrong.health.assistant.mq.service.Impl.prescriptionNoPayNum;

import cn.strong.letao.work.order.model.request.invalid.PrescriptionWaitPurchaseNumInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.PrescriptionPurchaseNumInvalidMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

@Data
@Component(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PrescriptionWaitPurchaseNumInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {
    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PrescriptionPurchaseNumInvalidMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), PrescriptionPurchaseNumInvalidMqMsg.class);
        PrescriptionWaitPurchaseNumInvalidEventReq req = new PrescriptionWaitPurchaseNumInvalidEventReq();
        req.setStartTime(msg.getStartTime());
        req.setEndTime(msg.getEndTime());
        req.setEventName(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT);
        req.setRequestId(IdWorker.getId());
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
