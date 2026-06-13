package com.drstrong.health.assistant.mq.service.Impl.consultReservation;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ConsultConfirmedCreateEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @ClassName
 * @Description 预约待确认
 * @Author zhangzhenwu
 * @Date 2025/11/19
 */
@Slf4j
@Component(WorkOrderEventConstant.PHONE_CONSULT_CREATE_BD_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class BdPhoneConsultCreatedEventDealImpl implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private ImRemotePlus imRemotePlus;
    private static final Integer IS_VIDEO_CONSULT = 1;

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ConsultConfirmedCreateEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ConsultConfirmedCreateEventMqMsg.class);
        boolean isVideoConsult = ObjectUtil.equals(eventMqMsg.getConsultType(), IS_VIDEO_CONSULT);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setRequestId(IdWorker.getId());
        healthExtraInfo.setConsultType(eventMqMsg.getConsultType());
        healthExtraInfo.setUcPatientId(eventMqMsg.getUcPatientId());
        PatientVO patientVO = workOrderEventParent.getPatientInfoByUcId(eventMqMsg.getUcPatientId());
        healthExtraInfo.setPatientId(patientVO.getId());
        healthExtraInfo.setUcPatientName(workOrderEventParent.getPatientName(patientVO));
        healthExtraInfo.setUcDoctorId(eventMqMsg.getUcDoctorId());
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcId(eventMqMsg.getUcDoctorId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByUcId(eventMqMsg.getUcDoctorId());
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setIcon(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(eventMqMsg.getUcPatientId(), eventMqMsg.getUcDoctorId());
        if (response != null && response.isSuccess()) {
            healthExtraInfo.setDoctorPatientGroupId(response.getData().getGroupId());
            healthExtraInfo.setAssistantPatientGroupId(response.getData().getPrivateGroupId());
        }
        healthExtraInfo.setAssistantDoctorGroupId(imRemotePlus.getDoctorDaGroupId(doctorVO.getUcUserId()));
        healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, healthExtraInfo.getUcPatientName()));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());

        healthExtraInfo.setConsultId(eventMqMsg.getConsultId());
        healthExtraInfo.setWorkOrderTask(getWorkOrderTask(eventMqMsg.getPatientName(), doctorVO.getName(), eventMqMsg.getExpectedStartTime(), eventMqMsg.getExpectedEndTime(),isVideoConsult));
        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setTitle(isVideoConsult? WorkOrderEventConstant.VIDEO_CONSULTATION_PENDING_CONFIRMATION_TITLE:WorkOrderEventConstant.PHONE_CONSULTATION_PENDING_CONFIRMATION_TITLE);
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setEventName(WorkOrderEventConstant.PHONE_CONSULT_CREATE_BD_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());

        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    private String getWorkOrderTask(String patientName, String doctorName, Date expectedStartTime, Date expectedEndTime, Boolean isVideoConsult) {
        return String.format(
                isVideoConsult? DoctorAssistantConstant.VIDEO_CONSULT_CONFIRM_WORK_ORDER_TASK_DESC:DoctorAssistantConstant.PHONE_CONSULT_CONFIRM_WORK_ORDER_TASK_DESC,
                patientName,
                doctorName,
                formatDateRange(expectedStartTime, expectedEndTime)
        );
    }

    private String formatDateRange(Date start, Date end) {
        SimpleDateFormat dateFormatter = new SimpleDateFormat("M月d日 HH:mm");
        SimpleDateFormat timeFormatter = new SimpleDateFormat("HH:mm");
        return dateFormatter.format(start) + "-" + timeFormatter.format(end);
    }
}
