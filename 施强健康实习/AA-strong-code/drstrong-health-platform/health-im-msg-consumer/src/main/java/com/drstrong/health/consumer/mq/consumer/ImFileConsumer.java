package com.drstrong.health.consumer.mq.consumer;

import com.drstrong.health.consumer.mq.service.ConsumerMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author xushaohua
 * @return 环信不关心回调结果，http返回200即可
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.im-consumer.rocketmq.topic.im-file-topic.new}", consumerGroup = "${health.im-consumer.rocketmq.consumer-group.im-consumer-file.new}")
public class ImFileConsumer implements RocketMQListener<String> {

    @Autowired
    private ConsumerMqService consumerMqService;

    @Override
    public void onMessage(String message) {
        consumerMqService.imFile(message);
    }
}