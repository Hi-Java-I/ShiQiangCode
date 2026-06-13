package com.naiterui.ehp.bs.recommend.mq.consumer;

import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 医生接诊开始后，1h内未开处方
 *
 * @author zhangzhenwu
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.recommend.rocketmq.topic.doctor-assisant-work-order-topic}", selectorExpression = "tagId_doctor_prescription_delay",
        consumerGroup = "${bs.recommend.rocketmq.consumer-group.doctor-prescription}")
@Slf4j
public class DoctorIssueConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private RecommendMqService recommendMqService;

    @Override
    public void onMessage(DoctorAssistantMqMsg workOrderMqMsg) {
        recommendMqService.doctorIssue(workOrderMqMsg);
    }
}
