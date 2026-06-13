package com.drstrong.health.assistant.mq.service.Impl.reminder;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.mq.workOrder.business.FollowUpRemindCreateMqMsg;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊提醒创建事件
 */
@Slf4j
@Component(WorkOrderEventConst.FOLLOWUP_REMINDER_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class ReminderCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Autowired
    ImServiceApi imServiceApi;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowUpRemindCreateMqMsg followUpRemindCreateMqMsg = new ObjectMapper().convertValue(request.getRequest(), FollowUpRemindCreateMqMsg.class);
        SaleCreateEventReq req = buildBaseEventInfo(request, SaleCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.REMINDER.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(followUpRemindCreateMqMsg);
        req.setProcessTitle(String.format(DoctorAssistantConstant.FOLLOW_UP_REMIND_PROCESS_TITLE, null == healthExtraInfo.getUcPatientName() ? "" : healthExtraInfo.getUcPatientName()));
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(healthExtraInfo.getErpSn());
        // 失效缓存 im消息，虚拟电话失效工单
        cacheImCommonWorkOrder(healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), WorkOrderBusinessType.REMINDER.getCode(),365);
        cacheTcccCommonWorkOrder(healthExtraInfo.getUcPatientId(), WorkOrderBusinessType.REMINDER.getCode(),365);
        return (JSONObject) JSONObject.toJSON(req);
    }


    private HealthExtraInfo fillExtraInfo(FollowUpRemindCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillReminder(healthExtraInfo,patientVO);
        healthExtraInfo.setPatientMedicationScheduleId(msg.getPatientMedicationScheduleId());
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.FOLLOW_UP_REMIND_TASK, null == patientVO.getName() ? "" : patientVO.getName()));
        return healthExtraInfo;
    }

}
