package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CheckSignForImAndSmsReadMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description CheckSignForImAndSmsReadConsumer
 * @since 2024/11/21
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.sinfor.imOrSms.read.check.topic}", selectorExpression = "${recommend.sinfor.imOrSms.read.check.tag}", consumerGroup = "${recommend.sinfor.imOrSms.read.check.group}")
public class CheckSignForImAndSmsReadConsumer implements RocketMQListener<CheckSignForImAndSmsReadMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg) {
        log.info("【{}】---【recommend服务】---【订单签收IM和SMS是否已读校验】---请求体：{}", checkSignForImAndSmsReadMqMsg.getMessageId(), JSON.toJSONString(checkSignForImAndSmsReadMqMsg));
        recommendFeignClient.checkSignForImAndSmsRead(checkSignForImAndSmsReadMqMsg);
        log.info("【{}】---【订单签收IM和SMS是否已读校验】---消费成功", checkSignForImAndSmsReadMqMsg.getMessageId());
    }
}
