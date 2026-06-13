package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.OrderSignForMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.sign.for.check.push.msg.topic}",
        consumerGroup = "${recommend.sign.for.check.push.msg.group}")
public class OrderSignForConsumer implements RocketMQListener<OrderSignForMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(OrderSignForMqMsg message) {
        log.info("【{}】---【recommend服务】---【订单签收，判断是否发送系统话术】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        recommendFeignClient.orderSignFor(message);
        log.info("【{}】---【订单签收，判断是否发送系统话术】---消费成功", message.getMessageId());
    }

}
