package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处理线下预约挂号的待办相关
 *
 * @author xushaohua
 * @since 2022/7/5
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.topic.backlog}",
        selectorExpression = MqConstant.TAGID_BACKLOG_CURE_RESERVE,
        consumerGroup = "${rocketmq.doctor.assistant.backlog.group}")
@Slf4j
public class BacklogConsumer implements RocketMQListener<BacklogMqMsg> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(BacklogMqMsg message) {
        doctorAssistantMqService.backlogCureReserve(message);
    }
}
