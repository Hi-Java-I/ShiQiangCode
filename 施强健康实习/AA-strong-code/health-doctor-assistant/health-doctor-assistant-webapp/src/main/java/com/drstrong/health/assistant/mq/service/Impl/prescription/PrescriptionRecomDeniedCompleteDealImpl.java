package com.drstrong.health.assistant.mq.service.Impl.prescription;


import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.complete.PrescriptionRecomDeniedCompleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.mq.workOrder.business.PrescriptionRecomDeniedCompleteMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author zhangzhenwu
 * @since 2024/06/13
 */
@Slf4j
@Component(PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PrescriptionRecomDeniedCompleteDealImpl implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PrescriptionRecomDeniedCompleteMqMsg completeMqMsg = new ObjectMapper().convertValue(request.getRequest(), PrescriptionRecomDeniedCompleteMqMsg.class);
        PrescriptionRecomDeniedCompleteEventReq req = new PrescriptionRecomDeniedCompleteEventReq();
        req.setUcDoctorId(completeMqMsg.getUcDoctorId());
        req.setPrescriptionRecomSn(completeMqMsg.getPrescriptionRecomSn());
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setProcessTitle(completeMqMsg.getProcessTitle());
        log.info("发送推荐处方审核未通过完成事件处理类：{}", JSONUtil.toJsonStr(req));
        return (JSONObject) JSONObject.toJSON(req);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return null;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }
}