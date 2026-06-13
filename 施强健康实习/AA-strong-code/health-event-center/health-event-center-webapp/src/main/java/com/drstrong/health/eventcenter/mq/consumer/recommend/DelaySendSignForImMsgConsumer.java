package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DelaySendSignForImMsgMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description DelaySendSignForImMsgConsumer
 * @since 2024/11/22
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.delay.send.sinfor.im.topic}",
        selectorExpression = "${recommend.delay.send.sinfor.im.tag}",
        consumerGroup = "${recommend.delay.send.sinfor.im.group}")
public class DelaySendSignForImMsgConsumer implements RocketMQListener<DelaySendSignForImMsgMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(DelaySendSignForImMsgMqMsg delaySendSignForImMsgMqMsg) {
        log.info("【{}】---【recommend服务】---【延迟发送订单签收IM消息】---请求体：{}", delaySendSignForImMsgMqMsg.getMessageId(), JSON.toJSONString(delaySendSignForImMsgMqMsg));
        recommendFeignClient.delaySendSignForImMsg(delaySendSignForImMsgMqMsg);
        log.info("【{}】---【延迟发送订单签收IM消息】---消费成功", delaySendSignForImMsgMqMsg.getMessageId());
    }
}
