package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ImMsgInfoMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zzw
 * @description ImToPrescriptionWaitBuyAiAgentConsumer
 * @since 2025/8/02
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${health.im-consumer.rocketmq.topic.prescription-wait-buy-ai-agent-topic}",
        consumerGroup = "${health.im-consumer.rocketmq.topic.prescription-wait-buy-ai-agent-group}"
)
public class ImToPrescriptionWaitBuyAiAgentConsumer implements RocketMQListener<ImMsgInfoMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(ImMsgInfoMqMsg imMsgInfoMqMsg) {
        log.info("【{}】---【recommend服务】---【发送患者消息至AI智能体】---请求体：{}", imMsgInfoMqMsg.getMessageId(), JSON.toJSONString(imMsgInfoMqMsg));
        recommendFeignClient.sendMsgToPrescriptionWaitBuyAiAgent(imMsgInfoMqMsg);
        log.info("【{}】---【发送患者消息至AI智能体】---消费成功", imMsgInfoMqMsg.getMessageId());
    }
}
