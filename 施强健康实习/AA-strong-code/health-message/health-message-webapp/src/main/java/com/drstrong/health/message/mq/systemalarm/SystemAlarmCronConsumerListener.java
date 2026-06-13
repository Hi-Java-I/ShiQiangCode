package com.drstrong.health.message.mq.systemalarm;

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
 * MQ消费者——系统告警（定时任务）
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.alarm.topic}", selectorExpression = MessageMqConstant.TAGID_MESSAGE_SYSTEM_ALARM_CRON, consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${rocketmq.system.alarm.group}")
public class SystemAlarmCronConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageMqService messageMqService;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        messageMqService.systemAlarmCron(baseMessage);
    }
}
