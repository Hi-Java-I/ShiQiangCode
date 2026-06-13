package com.drstrong.health.assistant.mq.consumer;

import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.SendPatientDiseaseMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/5/31
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.sendmsg.topic}",
        selectorExpression = MqConstant.TAGID_PATIENT_PAY_FOR_ASSISTANT_HELP_CONSULT,
        consumerGroup = "${rocketmq.doctor.assistant.sendmsg.group}")
@Slf4j
public class SendRecordConsumer implements RocketMQListener<SendPatientDiseaseMqMsg> {

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Override
    public void onMessage(SendPatientDiseaseMqMsg message) {
        doctorAssistantMqService.sendRecord(message);
    }
}
