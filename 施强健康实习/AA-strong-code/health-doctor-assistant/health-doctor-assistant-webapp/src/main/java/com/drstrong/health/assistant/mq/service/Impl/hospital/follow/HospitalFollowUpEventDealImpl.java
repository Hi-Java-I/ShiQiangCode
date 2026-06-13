package com.drstrong.health.assistant.mq.service.Impl.hospital.follow;

import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.AssistantCreateEventReq;
import cn.strong.letao.work.order.model.request.create.HospitalFollowupCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.HospitalFollowupCreateMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @ClassName HospitalFollowUpEventDealImpl
 * @Description 随访任务工单创建
 * @Author xuchenkang
 * @Date 2025/7/1 17:40
 */
@Slf4j
@Component(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class HospitalFollowUpEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {
    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        HospitalFollowupCreateMqMsg message = new ObjectMapper().convertValue(request.getRequest(), HospitalFollowupCreateMqMsg.class);
        HospitalFollowupCreateEventReq req = new HospitalFollowupCreateEventReq();
        req.setEventName(WorkOrderEventConst.HOSPITAL_FOLLOW_UP_CREATE_EVENT);
        req.setRequestId(IdWorker.getId());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setPriority(WorkOrderConstant.PRIORITY_LOW);
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setTitle(WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(message);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(HospitalFollowupCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_WORKER_ORDER_TASK,msg.getFollowupSequence().toString()));
        healthExtraInfo.setFollowupPlanDetailId(msg.getFollowupPlanDetailId());
        healthExtraInfo.setPatientPlanId(msg.getPatientPlanId());
        healthExtraInfo.setFollowupPlanId(msg.getFollowupPlanId());
        healthExtraInfo.setPatientInpInfoId(msg.getPatientInpInfoId());
        healthExtraInfo.setFollowupSequence(msg.getFollowupSequence());
        healthExtraInfo.setOrgId(msg.getOrgId());
        return healthExtraInfo;
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }
}
