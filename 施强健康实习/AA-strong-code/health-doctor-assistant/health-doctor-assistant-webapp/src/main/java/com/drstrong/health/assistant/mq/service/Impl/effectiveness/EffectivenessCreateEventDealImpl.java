package com.drstrong.health.assistant.mq.service.Impl.effectiveness;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessCreateMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 疗效判断工单-创建事件
 */
@Slf4j
@Component(WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectivenessCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        EffectivenessCreateMqMsg mqMsg = new ObjectMapper().convertValue(request.getRequest(), EffectivenessCreateMqMsg.class);
        SaleCreateEventReq req = buildBaseEventInfo(request, SaleCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.EFFECTIVENESS.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(mqMsg);
        req.setProcessTitle(String.format(DoctorAssistantConstant.EFFECTIVENESS_WORK_ORDER_TASK_DESC, null == healthExtraInfo.getUcPatientName() ? "" : healthExtraInfo.getUcPatientName()));
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(healthExtraInfo.getErpSn());
        // 失效缓存 im消息，虚拟电话失效工单
        cacheImCommonWorkOrder(healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), WorkOrderBusinessType.REMINDER.getCode());
        cacheTcccCommonWorkOrder(healthExtraInfo.getUcPatientId(), WorkOrderBusinessType.REMINDER.getCode());
        return (JSONObject) JSONObject.toJSON(req);
    }

   private HealthExtraInfo fillExtraInfo(EffectivenessCreateMqMsg msg){
       HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
       PatientVO patientVO = fillPatientInfoExtraInfo(msg,healthExtraInfo,Boolean.TRUE);
       fillDoctorInfoExtraInfo(msg,healthExtraInfo,Boolean.TRUE);
       fillBDInfoExtraInfo(msg,healthExtraInfo,Boolean.TRUE);
       fillImInfoExtraInfo(msg,healthExtraInfo,Boolean.TRUE);
       // 工单任务文案
       healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.EFFECTIVENESS_WORK_ORDER_TASK_DESC,healthExtraInfo.getUcPatientName()));
       // 用药周期ID
       healthExtraInfo.setPatientMedicationScheduleId(msg.getPatientMedicationScheduleId());
       // 处方编号
       healthExtraInfo.setSerialNumber(msg.getRecommendSerialNumber());
       // 处方编号ID
       healthExtraInfo.setPrescriptionId(msg.getPrescriptionId());
       // 提醒人
       healthExtraInfo.setReminder(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
       healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
       return healthExtraInfo;
   }


}
