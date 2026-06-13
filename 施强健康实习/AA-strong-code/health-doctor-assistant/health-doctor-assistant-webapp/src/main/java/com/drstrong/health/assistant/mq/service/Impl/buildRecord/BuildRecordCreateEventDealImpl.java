package com.drstrong.health.assistant.mq.service.Impl.buildRecord;

import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.BuildRecordCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.WorkOrderCenterEventTypeEnum;
import com.drstrong.health.common.mq.BuildRecordMqMsg;
import com.drstrong.health.common.mq.FillHealthInfoMqMsg;
import com.drstrong.health.common.mq.GuideConsultCreateEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 建档工单
 */
@Slf4j
@Component(WorkOrderEventConstant.BUILD_RECORD_CREAT_EVENT+WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class BuildRecordCreateEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        BuildRecordMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), BuildRecordMqMsg.class);
        BuildRecordCreateEventReq req = new BuildRecordCreateEventReq();
        HealthExtraInfo extraInfo = new HealthExtraInfo();
        extraInfo.setUcPatientId(eventMqMsg.getUcPatientId());
        extraInfo.setUcPatientName(eventMqMsg.getPatientName());
        extraInfo.setUcDoctorId(eventMqMsg.getUcDoctorId());
        extraInfo.setUcDoctorName(eventMqMsg.getDoctorName());
        extraInfo.setUcBDId(eventMqMsg.getBdUserId());
        extraInfo.setUcBDName(eventMqMsg.getBdName());
        extraInfo.setAcceptorId(eventMqMsg.getBdUserId());
        extraInfo.setAcceptorName(eventMqMsg.getBdName());
        extraInfo.setDoctorPatientGroupId(eventMqMsg.getGroupId());
        extraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        extraInfo.setReminder(eventMqMsg.getPatientName());
        extraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        extraInfo.setDoctorId(eventMqMsg.getDoctorId());
        extraInfo.setPatientId(eventMqMsg.getPatientId());
        extraInfo.setIcon(eventMqMsg.getPatientHeadUrl());
        extraInfo.setAssistantPatientGroupId(eventMqMsg.getPrivateGroupId());
        extraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.PATIENT_REGISTER_FILL_HEALTH_INFO, eventMqMsg.getDoctorName(),Optional.ofNullable(eventMqMsg.getPatientName()).orElse("")));
        req.setExtraInfo(extraInfo);
        req.setBelongUserErpSn(eventMqMsg.getErpId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        extraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.PATIENT_REGISTER_FILL_HEALTH_INFO, eventMqMsg.getDoctorName(),Optional.ofNullable(eventMqMsg.getPatientName()).orElse("")));
        req.setSource(WorkOrderSource.USER.getCode());
        req.setBelongUserId(eventMqMsg.getBdUserId());
        req.setEventName(WorkOrderCenterEventTypeEnum.PUT_ON_RECORD.getValue());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setRequestId(IdWorker.getId());
        log.info("【doctor-assistant】调用中台生成患者建档工单，入参为：{}", JSONObject.toJSONString(req));
        return (JSONObject) JSONObject.toJSON(req);
    }
}
