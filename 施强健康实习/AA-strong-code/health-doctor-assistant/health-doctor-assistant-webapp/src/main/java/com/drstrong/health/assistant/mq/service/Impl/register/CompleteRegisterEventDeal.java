package com.drstrong.health.assistant.mq.service.Impl.register;

import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @ClassName: CompleteRegisterEventDeal
 * @Description: 医生注册工单完成事件处理器
 * @Author: yaofeng
 * @create: 2024-07-19 10:53
 **/
@Slf4j
@Component("completeRegisterEventDeal")
public class CompleteRegisterEventDeal implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CreateDoctorRegisterOrderRequest doctorRegister = new ObjectMapper().convertValue(request.getRequest(), CreateDoctorRegisterOrderRequest.class);
        DoctorRegisterEventReq eventReq = new DoctorRegisterEventReq();
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setAssistantDoctorGroupId(doctorRegister.getMessageGroupId());
        healthExtraInfo.setDoctorId(doctorRegister.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorRegister.getDoctorUserId());
        healthExtraInfo.setUcBDId(doctorRegister.getBdUserId());
        healthExtraInfo.setUcBDName(doctorRegister.getBdUserName());
        eventReq.setRequestId(IdWorker.getId());
        eventReq.setEventName(WorkOrderEventConst.DOCTOR_REGISTER_COMPLETE_EVENT);
        eventReq.setTenantId(DockingConstant.TENANT_ID);
        eventReq.setExtraInfo(healthExtraInfo);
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
