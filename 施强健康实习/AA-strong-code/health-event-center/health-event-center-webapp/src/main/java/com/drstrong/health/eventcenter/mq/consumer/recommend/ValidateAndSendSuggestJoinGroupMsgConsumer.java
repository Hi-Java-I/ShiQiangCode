package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SuggestJoinGroupMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @title 复诊预约优化二期
 * @description 校验活动临观处方，发送50400系统消息
 * @author liping
 * @create 2023/9/10
 * @version 1.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.validate.and.send.suggest.join.group.topic}", consumerGroup = "${recommend.validate.and.send.suggest.join.group.group}")
public class ValidateAndSendSuggestJoinGroupMsgConsumer implements RocketMQListener<SuggestJoinGroupMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(SuggestJoinGroupMqMsg suggestJoinGroupMqMsg) {
        log.info("【{}】---【recommend服务】---【校验活动临观处方，发送50400系统消息】---请求体：{}", suggestJoinGroupMqMsg.getMessageId(), JSON.toJSONString(suggestJoinGroupMqMsg));
        recommendFeignClient.validateAndSendSuggestJoinGroupMsg(suggestJoinGroupMqMsg);
        log.info("【{}】---【校验活动临观处方，发送50400系统消息】---消费成功", suggestJoinGroupMqMsg.getMessageId());
    }

}
