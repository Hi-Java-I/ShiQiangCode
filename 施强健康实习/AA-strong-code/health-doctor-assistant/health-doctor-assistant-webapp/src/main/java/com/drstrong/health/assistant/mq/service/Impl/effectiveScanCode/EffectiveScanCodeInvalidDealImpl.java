package com.drstrong.health.assistant.mq.service.Impl.effectiveScanCode;

import cn.strong.letao.work.order.model.request.invalid.DaFollowInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeInvalidMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 有效扫码工单
 */
@Slf4j
@Component(EFFECTIVE_SCAN_CODE_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectiveScanCodeInvalidDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        EffectiveScanCodeInvalidMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), EffectiveScanCodeInvalidMqMsg.class);
        DaFollowInvalidEventReq req = new DaFollowInvalidEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setUcPatientId(msg.getUcPatientId());
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

}
