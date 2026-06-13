package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/25
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.recom.1h.stauts.judge.topic}",
        consumerGroup = "${recommend.recom.1h.stauts.judge.group}")
public class Recom1hStatusJudgeConsumer implements RocketMQListener<RecomStatusJudgeMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Override
    public void onMessage(RecomStatusJudgeMqMsg mqMsg) {
        log.info("【{}】---【recommend服务】---【判断处方的购买状态】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        recommendFeignClient.recom1hStatusJudge(mqMsg);
        log.info("【{}】---【判断处方的购买状态】---消费成功", mqMsg.getMessageId());
    }

}
