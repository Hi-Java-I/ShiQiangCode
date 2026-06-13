package com.drstrong.health.im.domain.mq;

import lombok.Data;

/**
 * @description: 发送mq参数封装
 * @author: xushaohua
 * @date: 2021-8-31
 */
@Data
public class MqMsg {

    /**
     * 一级消息：消息topic
     */
    private String topic;

    /**
     * 二级消息：消息topic对应的tags
     */
    private String tags;

    /**
     * 消息内容
     */
    private String content;
}
