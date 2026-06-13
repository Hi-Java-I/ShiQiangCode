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
 * 用药周期结束，发送工单消息取消人工回访
 *
 * @author zhangzhenwu
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}", selectorExpression = "tagId_judge_expire_patient_visit",
        consumerGroup = "${bs.doctor.rocketmq.consumer-group.expire-patient-event}")
@Slf4j
public class ExpireVisitConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorMqService doctorMqService;

    @SneakyThrows
    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        doctorMqService.expireVisit(doctorAssistantMqMsg);
    }
}
