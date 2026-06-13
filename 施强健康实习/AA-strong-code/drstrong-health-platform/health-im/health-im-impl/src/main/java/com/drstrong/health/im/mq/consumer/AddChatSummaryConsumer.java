/*
package com.drstrong.health.im.mq.consumer;

import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.im.mq.service.ImMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.im.rocketmq.topic.add-chat-summary-notice}",
        consumerGroup = "${health.im.rocketmq.consumer-group.add-chat-summary-notice}")
@Slf4j
public class AddChatSummaryConsumer implements RocketMQListener<AddChatSummaryLogMqMsg> {

    @Autowired
    private ImMqService imMqService;

    @Override
    public void onMessage(AddChatSummaryLogMqMsg message) {
        imMqService.addChatSummary(message);
    }

}
*/
