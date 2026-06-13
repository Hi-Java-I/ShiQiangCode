package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScanCheckPatientDiseaseMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.scan.check.patient.disease.topic}",
        consumerGroup = "${cure.scan.check.patient.disease.group}")
public class ScanCheckPatientDiseaseConsumer implements RocketMQListener<ScanCheckPatientDiseaseMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ScanCheckPatientDiseaseMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【判断是否存在诊疗记录创建有效扫码工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.checkPatientDiseaseAndCreateEffectiveScanCode(message);
        log.info("【{}】---【判断是否存在诊疗记录创建有效扫码工单】---消费成功", message.getMessageId());
    }

}
