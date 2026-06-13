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
 * 处方支付成功回调，是否处于活动中的处方
 *
 * @author zhangzhenwu
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.recommend.rocketmq.topic.prescription-pay-success-delay-msg}",
        consumerGroup = "${bs.recommend.rocketmq.consumer-group.prescription-pay-success}")
@Slf4j
public class ActivityPrescriptionConsumer implements RocketMQListener<ConsultMqMsg> {

    @Autowired
    private RecommendMqService recommendMqService;


    @Override
    public void onMessage(ConsultMqMsg consultMqMsg) {
        recommendMqService.activityPrescription(consultMqMsg);
    }
}
