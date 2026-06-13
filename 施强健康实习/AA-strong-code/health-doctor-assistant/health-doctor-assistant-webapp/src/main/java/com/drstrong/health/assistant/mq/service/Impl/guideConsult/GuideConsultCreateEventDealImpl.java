package com.drstrong.health.assistant.mq.service.Impl.guideConsult;


import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.GuideConsultEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.GuideConsultCreateEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 创建导诊咨询工单事件
 */
@Slf4j
@Component("guideConsultCreateEventDeal")
public class GuideConsultCreateEventDealImpl implements IDealEventStrategy {

    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Value(value = "#{${guide.workOrder.task}}")
    private Map<String, String> guideWorkOrderTask;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        GuideConsultCreateEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), GuideConsultCreateEventMqMsg.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        long requestId = IdWorker.getId();
        healthExtraInfo.setRequestId(requestId);
        healthExtraInfo.setUcPatientId(eventMqMsg.getUcPatientId());
        PatientVO patientVO = workOrderEventParent.getPatientInfoByUcId(eventMqMsg.getUcPatientId());
        healthExtraInfo.setPatientId(patientVO.getId());
        healthExtraInfo.setUcPatientName(workOrderEventParent.getPatientName(patientVO));
        healthExtraInfo.setIcon(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, workOrderEventParent.getPatientName(patientVO)));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        if (Objects.isNull(eventMqMsg.getTriggerType())) {
            healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.GUIDE_CONSULT_WORK_ORDER_TASK_DESC, workOrderEventParent.getPatientName(patientVO)));
        } else {
            healthExtraInfo.setWorkOrderTask(getWorkOrderTask(eventMqMsg));
        }
        healthExtraInfo.setGuideConsultGroupId(eventMqMsg.getGuideConsultGroupId());
        GuideConsultEventReq guideConsultEventReq = new GuideConsultEventReq();
        guideConsultEventReq.setExtraInfo(healthExtraInfo);
        guideConsultEventReq.setPriority(WorkOrderPriority.HIGH.getCode());
        guideConsultEventReq.setTitle("导诊咨询");
        guideConsultEventReq.setSource(WorkOrderSource.USER.getCode());
        guideConsultEventReq.setEventName(WorkOrderEventConstant.GUIDE_CONSULT_CREATE_EVENT);
        guideConsultEventReq.setTenantId(DockingConstant.TENANT_ID);
        guideConsultEventReq.setRequestId(requestId);
        return (JSONObject) JSONObject.toJSON(guideConsultEventReq);
    }

    private String getWorkOrderTask(GuideConsultCreateEventMqMsg eventMqMsg) {
        String key = eventMqMsg.getTriggerType() + StrUtil.DASHED + eventMqMsg.getUserSource();
        String str = guideWorkOrderTask.get(key);
        if (StringUtils.isEmpty(str)) {
            str = guideWorkOrderTask.get(eventMqMsg.getTriggerType().toString());
        }
        return str;
    }
}
