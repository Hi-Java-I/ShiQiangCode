package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 医生接诊开始后，1h内未开处方
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/7/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.assistant.work.order.topic}", selectorExpression = "${recommend.doctor.prescription.delay.tag}", consumerGroup = "${recommend.doctor.prescription.delay.group}")
public class DoctorIssueConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg workOrderMqMsg) {
        log.info("【{}】---【recommend服务】---【医生接诊开始后，1h内未开处方】---请求体：{}", workOrderMqMsg.getMessageId(), JSON.toJSONString(workOrderMqMsg));
        recommendFeignClient.doctorIssue(workOrderMqMsg);
        log.info("【{}】---【医生接诊开始后，1h内未开处方】---消费成功", workOrderMqMsg.getMessageId());
    }
}
