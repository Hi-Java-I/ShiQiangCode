package com.naiterui.ehp.bs.patient.mq;


import com.drstrong.health.common.mq.WeChatMqMsg;
import com.naiterui.ehp.bs.patient.mq.service.PatientMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * mq消费者
 *
 * @author zkp
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.patient.rocketmq.topic.im-wechat-topic}", consumerGroup = "${bs.patient.rocketmq.consumer-group.im-wechat-consumer-group}")
@Slf4j
public class WeChatMessageConsumer implements RocketMQListener<WeChatMqMsg> {

    @Autowired
    PatientMqService patientMqService;

    @Override
    public void onMessage(WeChatMqMsg weChatMqMsg) {
        patientMqService.weChatMessage(weChatMqMsg);
    }
}
