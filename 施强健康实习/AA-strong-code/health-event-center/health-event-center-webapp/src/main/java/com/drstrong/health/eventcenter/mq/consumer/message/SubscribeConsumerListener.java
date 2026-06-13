package com.drstrong.health.eventcenter.mq.consumer.message;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.eventcenter.feign.message.MessageFeignClient;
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
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${message.subscribe.topic}", selectorExpression = "${message.subscribe.tag}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${message.subscribe.group}")
public class SubscribeConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(BaseMessage message) {
        log.info("【{}】---【message服务】---【订阅消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageFeignClient.subscribeSend(message);
        log.info("【{}】---【订阅消息】---消费成功", message.getMessageId());
    }

}