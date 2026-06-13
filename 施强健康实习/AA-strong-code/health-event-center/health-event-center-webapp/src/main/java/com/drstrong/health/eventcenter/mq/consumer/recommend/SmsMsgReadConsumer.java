package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SmsMsgReadMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description SmsMsgReadConsumer
 * @since 2024/11/22
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.sms.read.topic}",
        selectorExpression = "${recommend.sms.read.tag}",
        consumerGroup = "${recommend.sms.read.group}")
public class SmsMsgReadConsumer implements RocketMQListener<SmsMsgReadMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(SmsMsgReadMqMsg smsMsgReadMqMsg) {
        log.info("【{}】---【recommend服务】---【SMS短信已读通知】---请求体：{}", smsMsgReadMqMsg.getMessageId(), JSON.toJSONString(smsMsgReadMqMsg));
        recommendFeignClient.smsMsgRead(smsMsgReadMqMsg);
        log.info("【{}】---【SMS短信已读通知】---消费成功", smsMsgReadMqMsg.getMessageId());
    }
}
