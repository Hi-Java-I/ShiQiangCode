/*
package com.drstrong.health.im.mq.utils;

import com.drstrong.health.im.domain.mq.MqMsg;
import com.drstrong.health.im.mq.msg.AssistantSwitchMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

*/
/**
 * @description: 发送RocketMq工具类
 * @author: xushaohua
 * @date: 2021-9-2
 *//*

@Component
@Slf4j
public class RocketMqSupport {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    public void sendSyn(String topic, String tags, AssistantSwitchMqMsg msg) {
        log.info("send发送消息 topic={}, tags={}, msg={}", topic, tags, msg);
        rocketMQTemplate.send(topic
                + (StringUtils.isEmpty(tags) ? "" : ":" + tags), MessageBuilder.withPayload(msg).build());
    }

    public void send(MqMsg mqMsg) {
        log.info("send发送同步消息 mqMsg={}", mqMsg);
        rocketMQTemplate.send(mqMsg.getTopic() + (StringUtils.isEmpty(mqMsg.getTags())
                ? "" : ":" + mqMsg.getTags()), MessageBuilder.withPayload(mqMsg.getContent()).build());
    }

    public void asyncSend(MqMsg mqMsg, SendCallback sendCallback) {
        log.info("asyncSend发送异步消息 mqMsg={}", mqMsg);
        rocketMQTemplate.asyncSend(mqMsg.getTopic() + (StringUtils.isEmpty(mqMsg.getTags())
                ? "" : ":" + mqMsg.getTags()), mqMsg.getContent(), sendCallback);
    }

    public void syncSendOrderly(MqMsg mqMsg) {
        log.info("syncSendOrderly发送无返回消息 mqMsg={}", mqMsg);
        rocketMQTemplate.sendOneWay(mqMsg.getTopic() + (StringUtils.isEmpty(mqMsg.getTags())
                ? "" : ":" + mqMsg.getTags()), mqMsg.getContent());
    }
}
*/
