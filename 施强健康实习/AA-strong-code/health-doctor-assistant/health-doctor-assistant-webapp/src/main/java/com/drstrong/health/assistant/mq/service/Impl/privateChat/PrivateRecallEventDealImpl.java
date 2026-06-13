package com.drstrong.health.assistant.mq.service.Impl.privateChat;


import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.health.PrivateReplyType;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.PrivateReplyEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.CommonImEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;
import static com.drstrong.health.assistant.mq.service.Impl.privateChat.PrivateRecallEventDealImpl.DEAL_NAME;

/**
 * 时间紧张，中台那边没时间加事件了，只能复用原来的
 * IM消息撤回事件
 * 当患者消息撤回时触发
 * 私聊BD工单失效
 */
@Slf4j
@Component(DEAL_NAME+WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PrivateRecallEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    public static final String DEAL_NAME = "privateRecallEvent";

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        log.info("privateRecallEventDeal request:{}",JSONObject.toJSONString(request));
        CommonImEventMqMsg message = new ObjectMapper().convertValue(request.getRequest(), CommonImEventMqMsg.class);
        PrivateReplyEventReq req = new PrivateReplyEventReq();
        Assert.isFalse(message.getGroupId() == null,()->new BusinessException("获取私聊群失败"));
        req.setRequestId(IdWorker.getId());
        req.setEventName(WorkOrderEventType.PRIVATE_REPLY_EVENT.getName());
        req.setAssistantPatientGroupId(message.getGroupId());
        req.setType(PrivateReplyType.PATIENT_ALL_MSG_REVOKE.getCode());
        req.setReason(StrUtil.isEmpty(message.getReason()) ? WorkOrderConstant.AutoCompleteReason.PRIVATE_CHAT_REVOKE_ALL_MESSAGE : message.getReason());
        req.setContent(new WorkOrderContent());
        log.info("调用中台接口处理BD工单，入参为：{}", request);
        return (JSONObject) JSONObject.toJSON(req);
    }
}
