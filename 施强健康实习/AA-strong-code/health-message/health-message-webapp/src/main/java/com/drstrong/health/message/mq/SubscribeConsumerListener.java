package com.drstrong.health.message.mq;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.message.mq.constant.MessageMqConstant;
import com.drstrong.health.message.mq.service.MessageMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQ消费者——订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.subscribe.topic}", selectorExpression = MessageMqConstant.MESSAGE_SUBSCRIBE_TOPIC_TAG, consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${rocketmq.consumer.group}")
public class SubscribeConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageMqService messageMqService;

    @Override
    public void onMessage(BaseMessage message) {
        messageMqService.subscribeSend(message);
    }

}