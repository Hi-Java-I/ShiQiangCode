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
 * MQ消费者——订单推送失败报警 （定时任务）
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${message.system.alarm.topic}", selectorExpression = "${message.order.send.alarm.tag}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${message.order.send.alarm.group}")
public class OrderSendConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        log.info("【{}】---【message服务】---【订单推送失败报警（定时任务）】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        messageFeignClient.orderSend(baseMessage);
        log.info("【{}】---【订单推送失败报警（定时任务）】---消费成功", baseMessage.getMessageId());
    }
}
