package com.drstrong.health.assistant.mq.service.Impl.privateChat;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.CreatePrivateChatWorkOrderReq;
import cn.strong.letao.work.order.model.request.invalid.DaFollowInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.DOCTOR_INVALID_NO_REPLY_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @ClassName DoctorNoReplyEventDealImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/28 17:53
 */
@Slf4j
@Component(DOCTOR_INVALID_NO_REPLY_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class DoctorInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        log.info("医生私聊工单自动完成延时构建消息request：{}", request);
        DaFollowInvalidEventReq message = new ObjectMapper().convertValue(request.getRequest(), DaFollowInvalidEventReq.class);
        message.setRequestId(IdWorker.getId());
        log.info("医生私聊工单自动完成构建消息发送中台req：{}", message);
        return (JSONObject) JSONObject.toJSON(message);
    }
}
