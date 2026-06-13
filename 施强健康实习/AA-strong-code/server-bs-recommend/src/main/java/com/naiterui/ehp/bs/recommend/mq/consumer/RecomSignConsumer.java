package com.naiterui.ehp.bs.recommend.mq.consumer;


import com.drstrong.health.common.mq.ConsultMqMsg;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 处方补签
 * @author zhangzhenwu
 */
@Component
@RocketMQMessageListener(topic = "${bs.recommend.rocketmq.topic.recom-sign-retry}",
        consumerGroup = "${bs.recommend.rocketmq.consumer-group.recom-sign-retry}", consumeThreadMax = 3)
@Slf4j
public class RecomSignConsumer implements RocketMQListener<ConsultMqMsg> {

    @Autowired
    private IPrescriptionService prescriptionService;

    @Override
    public void onMessage(ConsultMqMsg consultMqMsg) {
        log.info("topic:bs.recommend.rocketmq.topic.recom-sign-retry, consultMqMsg:{}", consultMqMsg);
//        prescriptionService.mqRecomSignRetry(consultMqMsg.getRecomId());
    }
}
