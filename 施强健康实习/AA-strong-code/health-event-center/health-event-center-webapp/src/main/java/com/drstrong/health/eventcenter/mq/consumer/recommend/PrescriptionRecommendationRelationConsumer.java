package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DealRecomRelationMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${prescription.recommendation.relation.topic}",
        selectorExpression = "${prescription.recommendation.relation.tag}",
        consumerGroup = "${prescription.recommendation.relation.group}")
public class PrescriptionRecommendationRelationConsumer implements RocketMQListener<DealRecomRelationMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(DealRecomRelationMqMsg dealRecomRelationMqMsg) {
        log.info("【{}】---【recommend服务】---【开方推荐方关联父处方处理】---请求体：{}", dealRecomRelationMqMsg.getMessageId(), dealRecomRelationMqMsg);
        Result<Void> result = recommendFeignClient.dealRecomRelation(dealRecomRelationMqMsg);
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("【{}】---【处方推荐关系处理】---消费失败", dealRecomRelationMqMsg.getMessageId());
            throw new BusinessException("开方推荐方关联父处方处理失败");
        }
        log.info("【{}】---【处方推荐关系处理】---消费成功", dealRecomRelationMqMsg.getMessageId());
    }
}
