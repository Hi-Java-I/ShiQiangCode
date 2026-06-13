package com.drstrong.health.eventcenter.mq.consumer.recommend;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ValidCaseRecordGenerate;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.valid.case.record.generate.topic}", consumerGroup = "${recommend.valid.case.record.generate.group}")
public class ValidCaseRecordGenerateConsumer implements RocketMQListener<ValidCaseRecordGenerate> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(ValidCaseRecordGenerate mqMsg) {
        log.info("【{}】---【recommend服务】---【处理有效病例判定生成】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        recommendFeignClient.validCaseRecordGenerate(mqMsg);
        log.info("【{}】---【处理有效病例判定生成】---消费成功", mqMsg.getMessageId());
    }
}
