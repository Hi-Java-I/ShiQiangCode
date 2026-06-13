package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CheckPatientSignForMsgReadMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description CreateSignForEventDelayConsumer
 * @since 2024/7/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.recommend.inform.patient.signFor.delay.topic}", selectorExpression = "${bs.recommend.create.signFor.event.delay.tag}", consumerGroup = "${bs.recommend.create.signFor.event.delay.group}")
public class CreateSignForEventDelayConsumer implements RocketMQListener<CheckPatientSignForMsgReadMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        log.info("【{}】---【recommend服务】---【订单签收时判断消息是否已读(第二次)】--- 请求体:{}", checkPatientSignForMsgReadMqMsg.getMessageId(), JSON.toJSONString(checkPatientSignForMsgReadMqMsg));
        recommendFeignClient.createSignForEventDelayMsg(checkPatientSignForMsgReadMqMsg);
        log.info("【{}】---【recommend服务】---【订单签收时判断消息是否已读(第二次)】--- 消费成功", checkPatientSignForMsgReadMqMsg.getMessageId());
    }

}
