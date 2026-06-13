package com.drstrong.health.assistant.mq.service.Impl.toAddFollowupDate;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.ToAddFollowupDateCreateMqMsg;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.TO_ADD_FOLLOWUP_DATE_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 待添加复诊日期工单
 */
@Slf4j
@Component(TO_ADD_FOLLOWUP_DATE_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class ToAddFollowupDateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        ToAddFollowupDateCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), ToAddFollowupDateCreateMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.TO_ADD_FOLLOWUP_DATE.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(ToAddFollowupDateCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        DoctorVO doctorVO = fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        BsUserInfoVO bsUserInfoVO = fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(msg.getAccountType(), doctorVO, patientVO, bsUserInfoVO));
        healthExtraInfo.setPatientDiseaseId(msg.getPatientDiseaseId());
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
        return healthExtraInfo;
    }

    private String buildWorkOrderTask(Integer accountType, DoctorVO doctorVO, PatientVO patientVO, BsUserInfoVO bsUserInfoVO) {
        String name = "";
        if (AccountTypeEnum.isAssistant(accountType) && Objects.nonNull(bsUserInfoVO)) {
            name = bsUserInfoVO.getUserName();
        }
        if (AccountTypeEnum.isDoctor(accountType)) {
            name = doctorVO.getName();
        }
        if (AccountTypeEnum.isPatient(accountType)) {
            name = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        }
        return String.format(WorkOrderEventConstant.TO_ADD_FOLLOWUP_DATE_CREATE_EVENT_WORK_ORDER_TASK, AccountTypeEnum.getDescriptionByValue(accountType), name);
    }

}
