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
 * MQ消费者——订单推送失败报警 （定时任务）
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.alarm.topic}", selectorExpression = MessageMqConstant.TAGID_MESSAGE_OREDRSEND_ALARM,
        consumeMode = ConsumeMode.ORDERLY,
        consumerGroup = "${rocketmq.order.send.alarm.group}")
public class OrderSendConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageMqService messageMqService;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        messageMqService.orderSend(baseMessage);
    }
}
