package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MedicationRecommendationEsignMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/6/12 19:28
 * @ClassName: DealMedicationRecommendationSmsConsumer
 * @Description : 用药建议处方签署消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${recommend.medication.recommendation.esign.topic}",
        selectorExpression = "${recommend.medication.recommendation.esign.tag}",
        consumerGroup = "${recommend.medication.recommendation.esign.group}"
)
public class DealMedicationRecommendationEsignConsumer implements RocketMQListener<MedicationRecommendationEsignMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg) {
        log.info("【{}】---【recommend服务】---【用药建议签署处方文件】---请求体：{}", medicationRecommendationEsignMqMsg.getMessageId(), JSON.toJSONString(medicationRecommendationEsignMqMsg));
        recommendFeignClient.dealMedicationRecommendationEsign(medicationRecommendationEsignMqMsg);
        log.info("【{}】---【用药建议签署处方文件】---消费成功", medicationRecommendationEsignMqMsg.getMessageId());
    }
}
