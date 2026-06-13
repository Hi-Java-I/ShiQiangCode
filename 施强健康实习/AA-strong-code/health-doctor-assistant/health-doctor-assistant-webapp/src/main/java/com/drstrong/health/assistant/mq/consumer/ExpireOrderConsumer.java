package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2021/12/27
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.topic}",
        selectorExpression = MqConstant.TAGID_WORK_ORDER_EXPIRE,
        consumerGroup = "${rocketmq.doctor.assistant.expire.group}")
@Slf4j
public class ExpireOrderConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(DoctorAssistantMqMsg message) {
        doctorAssistantMqService.expireOrder(message);
    }

}
