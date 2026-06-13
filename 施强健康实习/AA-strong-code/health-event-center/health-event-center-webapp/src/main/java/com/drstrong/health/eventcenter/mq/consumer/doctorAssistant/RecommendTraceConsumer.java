package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.RecommendTraceMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.rocketmq.topic.recommend-trace-topic}", consumerGroup = "${recommend.rocketmq.recommendTrace.group}")
public class RecommendTraceConsumer implements RocketMQListener<RecommendTraceMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(RecommendTraceMqMsg message) {
        log.info("【{}】---【recommend服务】---【处方埋点事件】--- 请求体:{}", message.getMessageId(), JSON.toJSONString(message));
        boolean result = recommendFeignClient.recommendTraceMqMsg(message);
        if (!result) {
            log.error("【{}】---【recommend服务】---【处方埋点事件】--- 消费失败 result={}", message.getMessageId(), result);
            throw new BusinessException("【recommend服务】---【处方埋点事件】--- 消费失败");
        }
        log.info("【{}】---【recommend服务】---【处方埋点事件】--- 消费成功", message.getMessageId());
    }
}
