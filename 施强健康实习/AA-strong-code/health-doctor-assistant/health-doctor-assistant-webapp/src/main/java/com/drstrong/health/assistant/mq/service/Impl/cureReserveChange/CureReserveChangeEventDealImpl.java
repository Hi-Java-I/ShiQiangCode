package com.drstrong.health.assistant.mq.service.Impl.cureReserveChange;

/**
 * @ClassName CureReserveChangeEventDealImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/8/20 9:24
 */
import cn.strong.letao.work.order.constants.health.CureReserveChangeTypeEnum;
import cn.strong.letao.work.order.model.request.health.CureReserveChangeEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.CURE_RESERVE_CHANGE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author liping
 * @since 2022/12/5
 */
@Slf4j
@Component(CURE_RESERVE_CHANGE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class CureReserveChangeEventDealImpl implements IDealEventStrategy {

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CureReserveChangeMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), CureReserveChangeMqMsg.class);
        CureReserveChangeEventReq req = new CureReserveChangeEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setCureReserveId(msg.getCureReserveId());
        req.setChangeType(msg.getChangeType());
        req.setUcDoctorId(msg.getUcDoctorId());
        req.setUcPatientId(msg.getUcPatientId());
        if (Objects.equals(CureReserveChangeTypeEnum.CANCEL.getCode(),msg.getChangeType())){
            req.setReason(WorkOrderConstant.AutoCompleteReason.CURE_CANCEL_REASAON);
        }else if (Objects.equals(CureReserveChangeTypeEnum.WRITE_OFF.getCode(),msg.getChangeType())){
            req.setReason(WorkOrderConstant.AutoCompleteReason.CURE_WRITE_OFF_REASAON);
        }
        return (JSONObject) JSONObject.toJSON(req);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }
}
