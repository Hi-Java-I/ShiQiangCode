package com.drstrong.health.common.mq.support;

/**
 * mq消息标识
 * 保证每条消息都有唯一标志，解决幂等问题
 */
public interface IMqMessage {
    /**
     * 获取消息唯一标识，解决幂等问题
     */
    String getSerialNumber();
}
