package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.drstrong.health.common.mq.ConsultConfirmedCompleteEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 创建电话咨询待确认工单
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.complete.phone.consult.event.tag}",
        consumerGroup = "${cure.complete.phone.consult.group}")
public class PhoneConsultCompleteConsumer implements RocketMQListener<ConsultConfirmedCompleteEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ConsultConfirmedCompleteEventMqMsg eventMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【完成电话咨询工单】---请求体：{}", eventMqMsg.getMessageId(), eventMqMsg);
        doctorAssistantFeignClient.completePhoneConsultToBeConfirmed(eventMqMsg);
        log.info("【{}】---【完成电话咨询工单】---消费成功", eventMqMsg.getMessageId());
    }
}
