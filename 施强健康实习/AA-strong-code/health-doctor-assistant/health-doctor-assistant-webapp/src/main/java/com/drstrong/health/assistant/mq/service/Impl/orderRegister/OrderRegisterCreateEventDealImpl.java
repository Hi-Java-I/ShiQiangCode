package com.drstrong.health.assistant.mq.service.Impl.orderRegister;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.OrderRegisterCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.CureReserveMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/29
 */
@Slf4j
@Component("orderRegisterCreateEventDeal")
public class OrderRegisterCreateEventDealImpl implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CureReserveMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), CureReserveMqMsg.class);
        OrderRegisterCreateEventReq req = new OrderRegisterCreateEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setExtraInfo(buildExtraInfo(msg));
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(CureReserveMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setOrderNumber(msg.getReserveSn());
        healthExtraInfo.setPatientId(msg.getPatientId());
        healthExtraInfo.setUcPatientId(msg.getUcPatientId());
        healthExtraInfo.setUcPatientName(msg.getPatientName());
        healthExtraInfo.setDoctorId(msg.getDoctorId());
        healthExtraInfo.setUcDoctorId(msg.getUcDoctorId());
        healthExtraInfo.setUcDoctorName(msg.getDoctorName());
        healthExtraInfo.setUcBDId(msg.getUcBdId());
        healthExtraInfo.setUcBDName(msg.getUcBdName());
        healthExtraInfo.setAssistantPatientGroupId(StringUtils.isEmpty(msg.getGroupId()) ? null : msg.getGroupId());
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setWorkOrderTask(buildWorkOrderTask(msg.getReserveSn()));
        healthExtraInfo.setReminderType(AccountTypeEnum.ASSISTANT.getValue());
        healthExtraInfo.setReminder(msg.getUcBdName());
        return healthExtraInfo;
    }

    private String buildWorkOrderTask(String reserveSn) {
        return String.format(WorkOrderConstant.ORDER_REGISTER, reserveSn);
    }

}
