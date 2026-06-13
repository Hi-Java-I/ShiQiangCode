package com.drstrong.health.message.ai.service;

import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import com.drstrong.health.message.model.request.MessageAIChatRecordEventRequest;

/**
 * @description: AI消息埋点服务类
 * @author: zhangzhenwu
 * @date: 2024-12-26
 */
public interface IMessageAIChatRecordEventService {

    /**
     * AI消息埋点mq
     * @param request
     */
    void aiMsgBurialPointMq(MessageAIChatRecordEventRequest request);

    /**
     * AI消息埋点事件
     * @param recordEventMqMsg
     */
    void aiMsgBurialPointEvent(MessageAIChatRecordEventMqMsg recordEventMqMsg);
}
