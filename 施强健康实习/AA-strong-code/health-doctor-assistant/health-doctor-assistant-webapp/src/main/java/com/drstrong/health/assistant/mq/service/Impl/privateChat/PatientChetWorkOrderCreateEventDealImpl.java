package com.drstrong.health.assistant.mq.service.Impl.privateChat;

import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.AssistantCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;


/**
 * 患者私聊健管工单创建事件
 */
@Slf4j
@Component(WorkOrderEventConstant.PATIENT_CHET_WORK_ORDER_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PatientChetWorkOrderCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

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
        //生成健管工单
        PrivateChatWorkOrderMqMsg message = new ObjectMapper().convertValue(request.getRequest(), PrivateChatWorkOrderMqMsg.class);
        AssistantCreateEventReq req = new AssistantCreateEventReq();
        req.setEventName(WorkOrderEventConst.ASSISTANT_CREATE_EVENT);
        req.setRequestId(IdWorker.getId());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setPriority(WorkOrderConstant.PRIORITY_MIDDLE);
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setWorkOrderBusinessType(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        BsUserInfoVO bdVo = workOrderEventParent.getBdUserInfoByUcId(message.getUcDoctorId());
        req.setBelongUserId(message.getBelongUserId());
        //获取患者信息
        PatientVO patientVo = workOrderEventParent.getPatientInfoByUcId(message.getUcPatientId());
        HealthExtraInfo healthExtraInfo = buildExtraInfo(message, patientVo, bdVo);
        req.setExtraInfo(healthExtraInfo);
        req.setContent(workOrderEventParent.buildPatientContent(message, patientVo));
        log.info("调用中台生成患者私聊工单接口，入参为：{}", request);
        super.cacheImRevocationCommonWorkOrder(healthExtraInfo.getAssistantPatientGroupId(), healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), 365);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(PrivateChatWorkOrderMqMsg message, PatientVO patientVo, BsUserInfoVO bdVo) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setUcPatientName(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        DoctorVO doctorVo = workOrderEventParent.getDoctorInfoByUcId(message.getUcDoctorId());
        healthExtraInfo.setDoctorId(doctorVo.getId());
        healthExtraInfo.setUcDoctorId(doctorVo.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVo.getName());
        healthExtraInfo.setUcBDId(bdVo.getUcUserId());
        healthExtraInfo.setUcBDName(bdVo.getUserName());
        healthExtraInfo.setIcon(patientVo.getHeadUrl());
        healthExtraInfo.setChatSummaryId(message.getChatSummaryId());
        healthExtraInfo.setIsComplaint(message.getIsComplaint());
        healthExtraInfo.setAssistantPatientGroupId(message.getAssistantPatientGroupId());
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(message.getUcPatientId(), message.getUcDoctorId());
        if (response != null && response.isSuccess()) {
            healthExtraInfo.setDoctorPatientGroupId(response.getData().getGroupId());
        }
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.PRIVATE_CHAT_STR, patientVo.getName()));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());
        return healthExtraInfo;
    }


}
