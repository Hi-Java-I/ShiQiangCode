package com.drstrong.health.assistant.mq.service.Impl.reserveNotCompleted;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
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

import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.RESERVE_NOT_COMPLETED_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 预约未完成工单创建事件
 */
@Slf4j
@Component(RESERVE_NOT_COMPLETED_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class ReserveNotCompletedCreateEventDealImpl implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CureReserveWorkOrderDTO dto = new ObjectMapper().convertValue(request.getRequest(), CureReserveWorkOrderDTO.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setRequestId(IdWorker.getId());
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoById(dto.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(dto.getDoctorId());
        if (bsUserInfoVO == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        PatientVO patientVO = workOrderEventParent.getPatientInfoById(dto.getPatientId());
        healthExtraInfo.setUcPatientId(patientVO.getUcUserId());
        healthExtraInfo.setPatientId(patientVO.getId());
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        healthExtraInfo.setUcPatientName(patientName);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, patientName));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setIcon(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        healthExtraInfo.setCureReserveId(dto.getCureReserveId());

        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(dto.getUcPatientId(), dto.getUcDoctorId());
        if (response != null && response.isSuccess()) {
            healthExtraInfo.setDoctorPatientGroupId(response.getData().getGroupId());
            healthExtraInfo.setAssistantPatientGroupId(response.getData().getPrivateGroupId());
        }

        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.RESERVE_NOT_COMPLETED_CREATE_EVENT_WORK_ORDER_TAST, patientName));
        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setEventName(WorkOrderEventConstant.RESERVE_NOT_COMPLETED_CREATE_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setProcessTitle(String.format(WorkOrderEventConstant.RESERVE_NOT_COMPLETED_CREATE_EVENT_PROCESS_TITLE, patientName));
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

}
