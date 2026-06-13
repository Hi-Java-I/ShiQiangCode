package com.drstrong.health.assistant.mq.service.Impl.effectiveScanCode;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeCreateMqMsg;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 有效扫码工单
 */
@Slf4j
@Component(EFFECTIVE_SCAN_CODE_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectiveScanCodeEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        EffectiveScanCodeCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), EffectiveScanCodeCreateMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.EFFECTIVE_SCAN_CODE.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(EffectiveScanCodeCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        DoctorVO doctorVO = fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        healthExtraInfo.setCureReserveId(msg.getCureReserveId());
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(msg, patientVO, doctorVO));
        return healthExtraInfo;
    }

    private String buildWorkOrderTask(EffectiveScanCodeCreateMqMsg msg, PatientVO patientVO, DoctorVO doctorVO) {
        String operateName = "";
        if (AccountTypeEnum.isDoctor(msg.getBusinessCreateAccountType())) {
            operateName = doctorVO.getName();
        } else if (AccountTypeEnum.isPatient(msg.getBusinessCreateAccountType())) {
            operateName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        }
        return String.format(WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_CREATE_EVENT_WORK_ORDER_TASK, operateName, AccountTypeEnum.getDescriptionByValue(msg.getBusinessCreateAccountType()), WorkOrderConstant.getBusinessSourceStrByType(msg.getBusinessSource()));
    }

}
