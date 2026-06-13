package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.docking.event.topic}",
//        selectorExpression = MqConstant.TAGID_WORK_ORDER_GENERATE,
        consumerGroup = "${rocketmq.doctor.assistant.docking.event.group}")
@Slf4j
public class DockingEventConsumer implements RocketMQListener<ChatRecordMqMsg> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(ChatRecordMqMsg message) {
        doctorAssistantMqService.dockingEvent(message);
    }

}
