package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PatientBindDoctorMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 患者绑定医生
 * @since 2024/11/26
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.patient.bind.doctor.event.topic}",
        selectorExpression = "${doctor.assistant.patient.bind.doctor.event.tag}",
        consumerGroup = "${doctor.assistant.patient.bind.doctor.event.group}")
public class PatientBindDoctorCousumer implements RocketMQListener<PatientBindDoctorMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PatientBindDoctorMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【患者绑定医生】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.patientBindDoctor(message);
        log.info("【{}】---【患者绑定医生】---消费成功", message.getMessageId());
    }
}