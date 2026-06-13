package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.uaa.mq.UaaMqConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.uaa.topic}",
        selectorExpression = UaaMqConstants.UAA_NOTIFICATION_LOGOUT_TAG,
        consumerGroup = "${rocketmq.uaa.logout.group}")
public class LogoutNotificationConsumer implements RocketMQListener<UserMessage> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(UserMessage message) {
        doctorAssistantMqService.logoutNotification(message);
    }
}
