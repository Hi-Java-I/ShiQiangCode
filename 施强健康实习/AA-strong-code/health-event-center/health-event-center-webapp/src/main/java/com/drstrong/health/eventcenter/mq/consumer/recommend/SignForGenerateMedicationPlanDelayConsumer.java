package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2023/6/25
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.rocketmq.topic.generate-medication-plan-topic}",
        selectorExpression = "${recommend.rocketmq.tag.sign-for-generate-medication-plan-delay-tag}",
        consumerGroup = "${recommend.rocketmq.group.sign-for-generate-medication-plan-delay-group}")
public class SignForGenerateMedicationPlanDelayConsumer implements RocketMQListener<MedicationPlanMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【recommend服务】---【签收生成用药计划（重试延时消息）】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendFeignClient.signForGenerateMedicationPlan(medicationPlanMqMsg);
        log.info("【{}】---【签收生成用药计划（重试延时消息）】---消费成功", medicationPlanMqMsg.getMessageId());
    }

}
