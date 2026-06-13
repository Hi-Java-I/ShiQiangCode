package com.naiterui.ehp.bs.recommend.mq.consumer;

import com.drstrong.health.common.mq.ConsultMqMsg;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处方30min未购，生产工单
 * @author zhangzhenwu
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.recommend.rocketmq.topic.doctor-assisant-work-order-topic}" ,selectorExpression="tagId_patient_payment_delay",
        consumerGroup = "${bs.recommend.rocketmq.consumer-group.patient-payment}")
@Slf4j
public class PendingPrescriptionConsumer implements RocketMQListener<ConsultMqMsg> {

    @Autowired
    private RecommendMqService recommendMqService;

    @Override
    public void onMessage(ConsultMqMsg consultMqMsg) {
        recommendMqService.pendingPrescription(consultMqMsg);
    }
}
