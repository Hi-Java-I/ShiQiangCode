package com.drstrong.health.assistant.mq.service.Impl.received;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.ToBeReceivedCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 待接诊创建事件(监管)
 */
@Slf4j
@Component("toBeReceivedCreateEventDeal")
public class ToBeReceivedCreateEventDealImpl implements IDealEventStrategy {

    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ToBeReceivedCreateEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ToBeReceivedCreateEventMqMsg.class);

        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setRequestId(IdWorker.getId());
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
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.DOCTOR_NAME, healthExtraInfo.getUcDoctorName()));
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.TO_BE_RECEIVED_CREATE_EVENT_WORDS
                , Optional.ofNullable(patientName).orElse("")
                , Optional.ofNullable(doctorVO.getName()).orElse("")
        ));
        healthExtraInfo.setConsultId(eventMqMsg.getConsultId());
        healthExtraInfo.setFreeType(eventMqMsg.getFreeType());
        ToBeReceivedCreateEventReq receivedCreateEventReq = new ToBeReceivedCreateEventReq();
        receivedCreateEventReq.setExtraInfo(healthExtraInfo);
        receivedCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        receivedCreateEventReq.setTitle(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_EVENT_TITLE);
        receivedCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        receivedCreateEventReq.setEventName(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_EVENT);
        receivedCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        receivedCreateEventReq.setRequestId(IdWorker.getId());
        cacheToBeReceivedWorkOrder(eventMqMsg.getUcPatientId(), eventMqMsg.getUcDoctorId());
        return (JSONObject) JSONObject.toJSON(receivedCreateEventReq);
    }

    private void cacheToBeReceivedWorkOrder(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            return;
        }
        String redisKey = RedisKeyGenerator.genWorkOrderToBeReceived(ucPatientId, ucDoctorId);
        redisTemplate.opsForValue().set(redisKey, WorkOrderEventConstant.TOBE_RECEIVED_CREATE_EVENT, 48, TimeUnit.HOURS);
    }

}
