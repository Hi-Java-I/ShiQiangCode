package com.naiterui.ehp.bs.doctor.mq.consumer;

import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.naiterui.ehp.bs.doctor.mq.service.DoctorMqService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 量表发送，患者未填写确认
 *
 * @author lilinqian
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}", selectorExpression = "tagId_scale_to_completed",
        consumerGroup = "${bs.doctor.rocketmq.consumer-group.scale_to_completed_event}")
@Slf4j
public class ScaleConfirmConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorMqService doctorMqService;

    @SneakyThrows
    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        doctorMqService.scaleConfirm(doctorAssistantMqMsg);
    }
}

