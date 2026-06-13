package com.drstrong.health.assistant.mq.service.Impl.hospital.follow;

import cn.strong.letao.work.order.model.request.invalid.DaFollowInvalidEventReq;
import cn.strong.letao.work.order.model.request.invalid.HospitalFollowInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @ClassName HospitalFollowupPlanInvalidEventDealImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/28 17:53
 */
@Slf4j
@Component(HOSPITAL_FOLLOW_UP_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class HospitalFollowupPlanInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        log.info("失效随访任务工单入参request：{}", request);
        HospitalFollowInvalidEventReq message = new ObjectMapper().convertValue(request.getRequest(), HospitalFollowInvalidEventReq.class);
        message.setRequestId(IdWorker.getId());
        log.info("失效随访任务工单完成构建消息发送中台req：{}", message);
        return (JSONObject) JSONObject.toJSON(message);
    }
}
