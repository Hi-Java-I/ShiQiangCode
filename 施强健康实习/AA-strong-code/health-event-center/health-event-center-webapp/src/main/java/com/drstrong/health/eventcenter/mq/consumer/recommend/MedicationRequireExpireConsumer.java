package com.drstrong.health.eventcenter.mq.consumer.recommend;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 续方申请超时未处理，自动过期
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.medication.require.expire.topic}", consumerGroup = "${recommend.medication.require.expire.group}")
public class MedicationRequireExpireConsumer implements RocketMQListener<MedicationRequireMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MedicationRequireMqMsg medicationRequireMqMsg) {
        log.info("【{}】---【recommend服务】---【续方申请超时未处理，自动过期】---请求体：{}", medicationRequireMqMsg.getMessageId(), JSON.toJSONString(medicationRequireMqMsg));
        recommendFeignClient.medicationRequireExpire(medicationRequireMqMsg);
        log.info("【{}】---【续方申请超时未处理，自动过期】---消费成功", medicationRequireMqMsg.getMessageId());
    }
}
