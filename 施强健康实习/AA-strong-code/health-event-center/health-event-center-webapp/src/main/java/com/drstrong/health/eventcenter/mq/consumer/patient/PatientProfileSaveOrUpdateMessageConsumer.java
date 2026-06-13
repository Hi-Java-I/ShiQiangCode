package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.profile.saveOrUpdate.topic}", consumerGroup = "${patient.profile.saveOrUpdate.group}")
public class PatientProfileSaveOrUpdateMessageConsumer implements RocketMQListener<PatientProfileSaveOrUpdateMqMsg> {

    @Resource
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(PatientProfileSaveOrUpdateMqMsg msg) {
        log.info("【{}】---【patient服务】---【保存或更新患者为本人的就诊人信息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        patientFeignClient.patientProfileSaveOrUpdate(msg);
        log.info("【{}】---【保存或更新患者为本人的就诊人信息】---消费成功", msg.getMessageId());
    }
}
