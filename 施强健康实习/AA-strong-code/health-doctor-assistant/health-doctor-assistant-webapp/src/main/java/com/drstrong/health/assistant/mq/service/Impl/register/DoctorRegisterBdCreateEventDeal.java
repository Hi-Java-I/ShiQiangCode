package com.drstrong.health.assistant.mq.service.Impl.register;

import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @ClassName: DoctorRegisterBdCreateEventDeal
 * @Description:
 * @Author: yaofeng
 * @create: 2024-07-18 14:36
 **/
@Slf4j
@Component("doctorRegisterBdCreateEventDeal")
public class DoctorRegisterBdCreateEventDeal implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CreateDoctorRegisterOrderRequest doctorRegister = new ObjectMapper().convertValue(request.getRequest(), CreateDoctorRegisterOrderRequest.class);
        DoctorRegisterEventReq eventReq = new DoctorRegisterEventReq();
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setAssistantDoctorGroupId(doctorRegister.getMessageGroupId());
        healthExtraInfo.setDoctorId(doctorRegister.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorRegister.getDoctorUserId());
        healthExtraInfo.setUcBDId(doctorRegister.getBdId());
        healthExtraInfo.setUcBDName(doctorRegister.getBdUserName());
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        healthExtraInfo.setReminder(doctorRegister.getDoctorName());
        healthExtraInfo.setParentWorkOrderId(doctorRegister.getAssistantWorkOrderId());
        healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.DOCTOR_REGISTER_BD_TASK_DESC,doctorRegister.getDoctorName()));
        healthExtraInfo.setErpSn(doctorRegister.getBdErpSn());
        eventReq.setTitle("医生:"+doctorRegister.getDoctorName());
        eventReq.setEventName(WorkOrderEventConst.DOCTOR_REGISTER_BD_EVENT);
        eventReq.setTenantId(DockingConstant.TENANT_ID);
        eventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        eventReq.setExtraInfo(healthExtraInfo);
        eventReq.setRequestId(IdWorker.getId());
        return (JSONObject) JSONObject.toJSON(eventReq);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }
}
