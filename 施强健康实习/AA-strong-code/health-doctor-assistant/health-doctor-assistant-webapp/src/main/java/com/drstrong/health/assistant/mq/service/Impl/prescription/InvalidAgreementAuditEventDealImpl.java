package com.drstrong.health.assistant.mq.service.Impl.prescription;

import cn.strong.letao.work.order.model.request.invalid.AgreementDeleteEventReq;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.mq.InvalidPrescriptionAuditMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.AGREEMENT_APPROVAL_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author huangpeng
 * @description 协定方待审核工单失效事件
 * @since 2024/10/16
 */
@Slf4j
@Component(AGREEMENT_APPROVAL_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class InvalidAgreementAuditEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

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
        InvalidPrescriptionAuditMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), InvalidPrescriptionAuditMqMsg.class);
        if (CollectionUtils.isEmpty(msg.getPrescriptionSnList())) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        AgreementDeleteEventReq req = new AgreementDeleteEventReq();
        req.setEventName(WorkOrderEventConstant.AGREEMENT_APPROVAL_INVALID_EVENT);
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setOrderSn(msg.getPrescriptionSnList());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setProcessTitle(msg.getInvalidLog());
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcIdV2(msg.getUcDoctorId());
        req.setUcDoctorName(doctorVO.getName());
        return (JSONObject) JSONObject.toJSON(req);
    }
}
