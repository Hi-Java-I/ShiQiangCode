package com.drstrong.health.assistant.mq.service.Impl.refund;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.RefundCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.mq.RefundToConfirmMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/12/5
 */
@Slf4j
@Component("refundCreateEventDeal")
public class RefundCreateEventDealImpl implements IDealEventStrategy {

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
        RefundToConfirmMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RefundToConfirmMqMsg.class);
        RefundCreateEventReq req = new RefundCreateEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        BsUserInfoVO bdVo = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        if (bdVo == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setExtraInfo(buildExtraInfo(msg, bdVo));
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(RefundToConfirmMqMsg message, BsUserInfoVO bdVo) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVo = workOrderEventParent.getPatientInfoById(message.getPatientId());
        healthExtraInfo.setPatientId(message.getPatientId());
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setUcPatientName(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());

        DoctorVO doctorVo = workOrderEventParent.getDoctorInfoById(message.getDoctorId());
        healthExtraInfo.setDoctorId(message.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorVo.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVo.getName());

        healthExtraInfo.setUcBDId(bdVo.getUcUserId());
        healthExtraInfo.setUcBDName(bdVo.getUserName());
        healthExtraInfo.setIcon(patientVo.getHeadUrl());
        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(patientVo.getUcUserId(), doctorVo.getUcUserId());
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setSerialNumber(message.getRecomSerialNumber());
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(message.getRecomSerialNumber()));
        healthExtraInfo.setAfterSaleNumber(message.getPostsaleSn());
        healthExtraInfo.setFollUpPlanId(message.getFollUpPlanId());
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        return healthExtraInfo;
    }

    private String buildWorkOrderTask(String recomSerialNumber) {
        return String.format(WorkOrderConstant.REFUND, recomSerialNumber);
    }

}
