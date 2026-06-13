package com.drstrong.health.eventcenter.mq.consumer.emr;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AutoSupplementMedicalRecordMsg;
import com.drstrong.health.eventcenter.feign.emr.EmrFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "emr", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.supplement.medical.record.topic}", consumerGroup = "${recommend.supplement.medical.record.group}")
public class AutoSupplementMedicalRecordConsumer implements RocketMQListener<AutoSupplementMedicalRecordMsg> {

    @Resource
    private EmrFeignClient emrFeignClient;

    @Override
    public void onMessage(AutoSupplementMedicalRecordMsg autoSupplementMedicalRecordMsg) {
        log.info("【{}】---【emr服务】---【自动默认14天为复诊日并提交确认】---请求体：{}", autoSupplementMedicalRecordMsg.getMessageId(), JSON.toJSONString(autoSupplementMedicalRecordMsg));
        emrFeignClient.autoSupplementMedicalRecord(autoSupplementMedicalRecordMsg);
        log.info("【{}】---【自动默认14天为复诊日并提交确认】---消费成功", autoSupplementMedicalRecordMsg.getMessageId());
    }
}
