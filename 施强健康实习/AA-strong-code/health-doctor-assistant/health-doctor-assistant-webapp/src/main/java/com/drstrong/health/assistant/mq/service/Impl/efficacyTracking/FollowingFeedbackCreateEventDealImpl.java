package com.drstrong.health.assistant.mq.service.Impl.efficacyTracking;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.business.FollowingFeedbackCreateMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constant.DoctorAssistantConstant.FOLLOWING_FEEDBACK_WORK_ORDER_TASK_DESC;
import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.FOLLOWING_FEEDBACK_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 疗效反馈创建工单
 *
 * @Author: zsy
 * @Date: 2024/11/6 13:46
 */
@Slf4j
@Component(FOLLOWING_FEEDBACK_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class FollowingFeedbackCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowingFeedbackCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), FollowingFeedbackCreateMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.FOLLOWING_FEEDBACK.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        req.setReason(msg.getReason());
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(FollowingFeedbackCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        // 用药周期ID
        healthExtraInfo.setPatientMedicationScheduleId(msg.getPatientMedicationScheduleId());
        // 处方编号
        healthExtraInfo.setSerialNumber(msg.getRecommendSerialNumber());
        // 处方编号ID
        healthExtraInfo.setPrescriptionId(msg.getPrescriptionId());
        // 随访计划ID
        healthExtraInfo.setFollUpPlanId(msg.getFollowUpPlanId());
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.FOLLOWING_FEEDBACK_WORK_ORDER_TASK_DESC, patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName()));
        healthExtraInfo.setFeedbackNumber(msg.getFeedbackNumber());
        // 疗效反馈id
        healthExtraInfo.setFollowUpPlanCardId(msg.getBadFollowUpPlanCardId());
        return healthExtraInfo;
    }

}
