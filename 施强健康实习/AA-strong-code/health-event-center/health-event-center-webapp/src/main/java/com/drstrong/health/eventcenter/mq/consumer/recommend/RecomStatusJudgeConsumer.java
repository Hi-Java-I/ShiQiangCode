package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@Deprecated
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.recom.stauts.judge.topic}",
        consumerGroup = "${recommend.recom.stauts.judge.group}")
public class RecomStatusJudgeConsumer implements RocketMQListener<RecomStatusJudgeMqMsg> {
    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value(value = "${doctor.assistant.work.order.event.topic}")
    private String workOrderEventTopic;

    @Value(value = "${doctor.assistant.prescription.not.pay.event.for.bd.tag}")
    private String prescriptionNotPayEventTag;

    @Override
    public void onMessage(RecomStatusJudgeMqMsg mqMsg) {
        log.info("【{}】---【recommend服务】---【处方状态判断处理】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        //处方状态正常且没有被购买，发送MQ至生成BD工单
        log.error("此consumer 已经废弃 RecomStatusJudgeConsumer");
        log.info("【{}】---【处方状态判断处理】---消费成功", mqMsg.getMessageId());
    }
}
