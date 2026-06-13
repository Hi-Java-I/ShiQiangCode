package com.drstrong.health.eventcenter.mq.consumer.recommend;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.RecomSignRetryMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;


/**
 * 处方签名重试
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.sign.retry.topic}", consumerGroup = "${recommend.sign.retry.group}")
public class RecommendSignRetryConsumer implements RocketMQListener<RecomSignRetryMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(RecomSignRetryMsg recomSignRetryMsg) {
        log.info("【{}】---【recommend服务】---【处方签名异常补签】---请求体：{}", recomSignRetryMsg.getMessageId(), recomSignRetryMsg);
        Result<Void> result = recommendFeignClient.newRecomSignRetry(recomSignRetryMsg);
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("【{}】---【处方签名异常补签】---消费失败", recomSignRetryMsg.getMessageId());
            throw new BusinessException("处方签名异常补签处理失败");
        }
        log.info("【{}】---【处方签名异常补签】---消费成功", recomSignRetryMsg.getMessageId());
    }
}
