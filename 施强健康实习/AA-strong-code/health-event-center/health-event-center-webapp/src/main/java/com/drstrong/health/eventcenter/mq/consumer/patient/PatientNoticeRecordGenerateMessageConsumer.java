package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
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
@RocketMQMessageListener(topic = "${patient.noticeRecord.generate.topic}", consumerGroup = "${patient.noticeRecord.generate.group}")
public class PatientNoticeRecordGenerateMessageConsumer implements RocketMQListener<PatientNoticeRecordMqMsg> {

    @Resource
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(PatientNoticeRecordMqMsg patientNoticeRecordMqMsg) {
        log.info("【{}】---【patient服务】---【处理生成患者通知】---请求体：{}", patientNoticeRecordMqMsg.getMessageId(), JSON.toJSONString(patientNoticeRecordMqMsg));
        patientFeignClient.handlePatientNoticeRecordSave(patientNoticeRecordMqMsg);
        log.info("【{}】---【处理生成患者通知】---消费成功", patientNoticeRecordMqMsg.getMessageId());
    }
}
