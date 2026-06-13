package com.drstrong.health.eventcenter.mq.consumer.recommend;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 处方支付成功回调，是否处于活动中的处方
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/7/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.prescription.pay.success.topic}", consumerGroup = "${recommend.prescription.pay.success.group}")
public class ActivityPrescriptionConsumer implements RocketMQListener<ConsultMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(ConsultMqMsg consultMqMsg) {
        log.info("【{}】---【recommend服务】---【处方支付成功回调，是否处于活动中的处方】---请求体：{}", consultMqMsg.getMessageId(), JSON.toJSONString(consultMqMsg));
        recommendFeignClient.activityPrescription(consultMqMsg);
        log.info("【{}】---【处方支付成功回调，是否处于活动中的处方】---消费成功", consultMqMsg.getMessageId());
    }
}
