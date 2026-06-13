package com.drstrong.health.eventcenter.mq.consumer.recommend;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AutoAdvanceMedicalRecordMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 预病历自动审核开方的Consumer
 *
 * @author liuqiuyi
 * @date 2025/11/19 14:36
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${auto.advance.medical.record.topic}", consumerGroup = "${auto.advance.medical.record.topic.group}")
public class AutoAdvanceMedicalRecordConsumer implements RocketMQListener<AutoAdvanceMedicalRecordMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg) {
        log.info("【{}】---【recommend服务】---【处理自动审核预病历】---请求体：{}", autoAdvanceMedicalRecordMqMsg.getMessageId(), JSON.toJSONString(autoAdvanceMedicalRecordMqMsg));
        Result<Void> voidResult = recommendFeignClient.autoAdvanceMedicalRecord(autoAdvanceMedicalRecordMqMsg);
        if (ObjectUtil.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("【{}】---【处理自动审核预病历】---消费失败", autoAdvanceMedicalRecordMqMsg.getMessageId());
            return;
        }
        log.info("【{}】---【处理自动审核预病历】---消费成功", autoAdvanceMedicalRecordMqMsg.getMessageId());
    }
}
