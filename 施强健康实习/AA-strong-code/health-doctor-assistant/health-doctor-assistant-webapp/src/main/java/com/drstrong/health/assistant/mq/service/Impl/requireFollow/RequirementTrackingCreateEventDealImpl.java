package com.drstrong.health.assistant.mq.service.Impl.requireFollow;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import cn.strong.letao.work.order.model.request.create.RequirementTrackingCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.RequireFollowWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessEvalCreateMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 需求跟踪工单创建
 */
@Slf4j
@Component(WorkOrderEventConst.REQUIREMENT_TRACKING_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class RequirementTrackingCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RequireFollowWorkOrderMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RequireFollowWorkOrderMqMsg.class);
        RequirementTrackingCreateEventReq req = buildBaseEventInfo(request, RequirementTrackingCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.REQUIREMENT_TRACKING.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(RequireFollowWorkOrderMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        healthExtraInfo.setReminder(String.format(DoctorAssistantConstant.PATIENT_NAME, patientName));
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        fillReminder(healthExtraInfo, patientVO);
        healthExtraInfo.setGuideConsultGroupId(msg.getGuideConsultGroupId());
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(msg.getWorkOrderTask());
        return healthExtraInfo;
    }

}
