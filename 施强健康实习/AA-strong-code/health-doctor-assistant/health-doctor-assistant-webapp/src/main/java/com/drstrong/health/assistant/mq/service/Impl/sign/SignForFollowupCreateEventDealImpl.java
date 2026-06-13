package com.drstrong.health.assistant.mq.service.Impl.sign;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.SignForFollowupCreateMqMsg;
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

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 签收工单（复诊预约二期）创建事件
 */
@Slf4j
@Component(SIGN_FOR_FOLLOWUP_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SignForFollowupCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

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
        SignForFollowupCreateMqMsg message = new ObjectMapper().convertValue(request.getRequest(), SignForFollowupCreateMqMsg.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();

        // 获取医生信息
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcId(message.getUcDoctorId());
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());

        // 获取患者信息
        PatientVO patientVo = workOrderEventParent.getPatientInfoByUcId(message.getUcPatientId());
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setPatientId(patientVo.getId());
        healthExtraInfo.setUcPatientName(workOrderEventParent.getPatientName(patientVo));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());

        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(doctorVO.getId());
        if (bsUserInfoVO == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());

        healthExtraInfo.setIcon(Optional.ofNullable(patientVo).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));

        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(message.getUcPatientId(), message.getUcDoctorId());
        if (response != null && response.isSuccess()) {
            healthExtraInfo.setDoctorPatientGroupId(response.getData().getGroupId());
            healthExtraInfo.setAssistantPatientGroupId(response.getData().getPrivateGroupId());
        }

        healthExtraInfo.setPatientMedicationScheduleId(message.getMedicationPlanId().toString());

        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setEventName(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setProcessTitle(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT_PROCESS_TITLE);
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        healthExtraInfo.setWorkOrderTask(WorkOrderEventConstant.SIGN_FOR_FOLLOWUP_CREATE_EVENT_WORK_ORDER_TAST);
        healthExtraInfo.setSerialNumber(message.getSerialNumber());
        cacheImCommonWorkOrder(healthExtraInfo.getUcPatientId(),healthExtraInfo.getUcDoctorId(), WorkOrderBusinessType.SIGN_FOR.getCode());
        cacheTcccCommonWorkOrder(healthExtraInfo.getUcPatientId(),WorkOrderBusinessType.SIGN_FOR.getCode());
        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

}
