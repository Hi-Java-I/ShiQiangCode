package com.drstrong.health.assistant.mq.service.Impl.received;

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
 * 待接诊创建事件(BD)
 */
@Slf4j
@Component("toBeReceivedForBdCreateEventDeal")
public class toBeReceivedCreateBDEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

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
        healthExtraInfo.setConsultId(eventMqMsg.getConsultId());
        healthExtraInfo.setFreeType(eventMqMsg.getFreeType());
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.TOBE_RECEIVED_WORK_ORDER_TASK_DESC, patientName));
        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setTitle(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_EVENT_TITLE);
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setEventName(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_BD_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setProcessTitle(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_BD_EVENT_PROCESS_TITLE);
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());
        cacheToBeReceivedWorkOrder(eventMqMsg.getUcPatientId(), eventMqMsg.getUcDoctorId());
        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

    private void cacheToBeReceivedWorkOrder(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            return;
        }
        String redisKey = RedisKeyGenerator.genWorkOrderToBeReceived(ucPatientId, ucDoctorId);
        redisTemplate.opsForValue().set(redisKey, WorkOrderEventConstant.TOBE_RECEIVED_CREATE_BD_EVENT, 48, TimeUnit.HOURS);
    }

}
