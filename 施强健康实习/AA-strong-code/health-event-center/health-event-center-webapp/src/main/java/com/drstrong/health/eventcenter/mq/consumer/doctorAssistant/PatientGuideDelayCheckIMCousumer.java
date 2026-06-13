package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PatientGuideDelayCheckIMMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description PatientGuideDelayCheckIMCousumer
 * @since 2024/11/26
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.patient.guide.delay.check.IMMsg.event.topic}",
        selectorExpression = "${doctor.assistant.patient.guide.delay.check.IMMsg.event.tag}",
        consumerGroup = "${doctor.assistant.patient.guide.delay.check.IMMsg.event.group}")
public class PatientGuideDelayCheckIMCousumer implements RocketMQListener<PatientGuideDelayCheckIMMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PatientGuideDelayCheckIMMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【判断患者导诊群五分钟内有无说话】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.patientGuideDelayCheckIM(message);
        log.info("【{}】---【判断患者导诊群五分钟内有无说话】---消费成功", message.getMessageId());
    }
}