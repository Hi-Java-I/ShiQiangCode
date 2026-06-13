package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MedicationRecommendationSmsMqMsg;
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
 * @Description : 用药建议短信消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${recommend.medication.recommendation.sms.topic}",
        selectorExpression = "${recommend.medication.recommendation.sms.tag}",
        consumerGroup = "${recommend.medication.recommendation.sms.group}"
)
public class DealMedicationRecommendationSmsConsumer implements RocketMQListener<MedicationRecommendationSmsMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg) {
        log.info("【{}】---【recommend服务】---【用药建议分享发送短信】---请求体：{}", medicationRecommendationSmsMqMsg.getMessageId(), JSON.toJSONString(medicationRecommendationSmsMqMsg));
        recommendFeignClient.dealMedicationRecommendationSms(medicationRecommendationSmsMqMsg);
        log.info("【{}】---【用药建议分享发送短信】---消费成功", medicationRecommendationSmsMqMsg.getMessageId());
    }
}
