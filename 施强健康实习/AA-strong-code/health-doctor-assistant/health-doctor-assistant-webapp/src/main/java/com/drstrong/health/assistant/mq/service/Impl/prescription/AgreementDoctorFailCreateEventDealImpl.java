package com.drstrong.health.assistant.mq.service.Impl.prescription;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.agreementprescription.AgreementDoctorFailCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.PrescriptionAuditNotPassMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author huangpeng
 * @description 协定方医生审核不通过BD工单创建事件
 * @since 2024/10/16
 */
@Slf4j
@Component(AGREEMENT_DOCTOR_FAIL_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class AgreementDoctorFailCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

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
        PrescriptionAuditNotPassMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), PrescriptionAuditNotPassMqMsg.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdInfoByUcUserId(msg.getBdUcUserId());
        if (Objects.isNull(bsUserInfoVO)) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcIdV2(msg.getUcDoctorId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setReminderType(AccountTypeEnum.ASSISTANT.getValue());
        healthExtraInfo.setReminder(bsUserInfoVO.getUserName());
        healthExtraInfo.setOrderSn(msg.getPrescriptionSn());
        healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
        AgreementDoctorFailCreateEventReq req = new AgreementDoctorFailCreateEventReq();
        req.setBelongUserId(bsUserInfoVO.getUcUserId());
        req.setBelongUserErpSn(bsUserInfoVO.getErpId().toString());
        req.setEventName(WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT);
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderSource.SYSTEM.getCode());
        req.setExtraInfo(healthExtraInfo);
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT_WORK_TASK, doctorVO.getName(), msg.getPrescriptionName()));
        req.setProcessTitle(WorkOrderEventConstant.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT_PROCESS_TITLE);
        return (JSONObject) JSONObject.toJSON(req);
    }

}
