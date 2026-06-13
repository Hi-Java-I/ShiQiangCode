package com.drstrong.health.assistant.mq.service.Impl.prescription;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.request.complete.AgreementCompleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.CompletePrescriptionAuditMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.AGREEMENT_APPROVAL_COMPLETE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author huangpeng
 * @description 协定方待审核工单完成事件
 * @since 2024/10/16
 */
@Slf4j
@Component(AGREEMENT_APPROVAL_COMPLETE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class CompleteAgreementAuditEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CompletePrescriptionAuditMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), CompletePrescriptionAuditMqMsg.class);
        if (StrUtil.isBlank(msg.getPrescriptionSn())) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        AgreementCompleteEventReq req = new AgreementCompleteEventReq();
        req.setEventName(WorkOrderEventConstant.AGREEMENT_APPROVAL_COMPLETE_EVENT);
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setOrderSn(msg.getPrescriptionSn());
        req.setProcessTitle(msg.getCompleteLog());
        return (JSONObject) JSONObject.toJSON(req);
    }
}
