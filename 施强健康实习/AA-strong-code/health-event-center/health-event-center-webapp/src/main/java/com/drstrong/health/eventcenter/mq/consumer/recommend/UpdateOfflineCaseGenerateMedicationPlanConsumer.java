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
        selectorExpression = "${recommend.rocketmq.tag.update-offline-case-generate-medication-plan-tag}",
        consumerGroup = "${recommend.rocketmq.group.update-offline-case-generate-medication-plan-group}")
public class UpdateOfflineCaseGenerateMedicationPlanConsumer implements RocketMQListener<MedicationPlanMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【recommend服务】---【编辑线下病历生成用药计划】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendFeignClient.updateOfflineCaseGenerateMedicationPlan(medicationPlanMqMsg);
        log.info("【{}】---【编辑线下病历生成用药计划】---消费成功", medicationPlanMqMsg.getMessageId());
    }

}
