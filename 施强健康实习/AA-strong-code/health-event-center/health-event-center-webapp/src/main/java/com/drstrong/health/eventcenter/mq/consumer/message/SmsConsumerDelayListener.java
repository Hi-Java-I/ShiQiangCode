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
 * MQ消费者——短信(延迟发送)(内部自己调用)
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${message.sms.delay.topic}", selectorExpression = "${message.sms.tag}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${message.sms.delay.group}")
public class SmsConsumerDelayListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(BaseMessage message) {
        log.info("【{}】---【message服务】---【短信(延迟发送)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageFeignClient.smsDelay(message);
        log.info("【{}】---【短信(延迟发送)】---消费成功", message.getMessageId());
    }
}