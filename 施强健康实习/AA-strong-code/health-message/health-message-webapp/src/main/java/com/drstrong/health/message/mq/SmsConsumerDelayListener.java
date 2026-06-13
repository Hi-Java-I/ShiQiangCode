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
 * MQ消费者——短信(延迟发送)(内部自己调用)
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/27
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.sms.delay.topic}", selectorExpression = MessageMqConstant.MESSAGE_SMS_TOPIC_TAG, consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${rocketmq.sms.delay.consumer}")
public class SmsConsumerDelayListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageMqService messageMqService;

    @Override
    public void onMessage(BaseMessage message) {
        messageMqService.smsDelay(message);
    }
}