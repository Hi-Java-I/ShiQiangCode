package com.drstrong.health.eventcenter.mq;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/4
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
    private BaseMessage baseMessage;
}
