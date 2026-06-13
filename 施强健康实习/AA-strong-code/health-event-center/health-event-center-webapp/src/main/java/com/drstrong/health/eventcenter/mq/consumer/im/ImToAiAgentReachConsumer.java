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
        topic = "${health.im-consumer.rocketmq.topic.ai.agent.reach.topic:topId_ai_message_reach}",
        consumerGroup = "${health.im-consumer.rocketmq.topic.ai.agent.reach.group:gId_ai_message_reach}"
)
public class ImToAiAgentReachConsumer implements RocketMQListener<ImMsgInfoMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(ImMsgInfoMqMsg imMsgInfoMqMsg) {
        log.info("【{}】---【recommend服务】---【已读回调更新AI触达】---请求体：{}", imMsgInfoMqMsg.getMessageId(), JSON.toJSONString(imMsgInfoMqMsg));
        recommendFeignClient.sendMsgAiAgentMessageReach(imMsgInfoMqMsg);
        log.info("【{}】---【已读回调更新AI触达】---消费成功", imMsgInfoMqMsg.getMessageId());
    }
}
