package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.privatechat.topic}",
        consumerGroup = "${rocketmq.doctor.assistant.privatechat.group}")
public class ChatRecordConsumer implements RocketMQListener<ChatRecordMqMsg> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(ChatRecordMqMsg chatRecordMqMsg) {
        doctorAssistantMqService.chatRecord(chatRecordMqMsg);
    }
}
