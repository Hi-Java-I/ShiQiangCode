package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.drstrong.health.common.mq.PostSaleFinishInvalidMedicationMqMsg;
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
        selectorExpression = "${recommend.rocketmq.tag.post-sale-invalid-medication-plan-tag}",
        consumerGroup = "${recommend.rocketmq.group.post-sale-invalid-medication-plan-group}")
public class PostSaleInvalidMedicationPlanConsumer implements RocketMQListener<PostSaleFinishInvalidMedicationMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(PostSaleFinishInvalidMedicationMqMsg postSaleFinishInvalidMedicationMqMsg) {
        log.info("【{}】---【recommend服务】---【售后单变为完成时，用药计划改为无效】---请求体：{}", postSaleFinishInvalidMedicationMqMsg.getMessageId(), JSON.toJSONString(postSaleFinishInvalidMedicationMqMsg));
        recommendFeignClient.postSaleInvalidMedicationPlan(postSaleFinishInvalidMedicationMqMsg);
        log.info("【{}】---【售后单变为完成时，用药计划改为无效】---消费成功", postSaleFinishInvalidMedicationMqMsg.getMessageId());
    }

}
