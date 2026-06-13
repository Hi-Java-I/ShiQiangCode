package com.drstrong.health.message.mq.service;

import com.drstrong.health.common.mq.BaseMessage;

/**
 * @author zws
 * 消息通知
 */
public interface NoticeMqService {
    /**
     * 消息存储
     *
     * @param message 消息体
     */
    void doctorNoticeSend(BaseMessage message);
}
