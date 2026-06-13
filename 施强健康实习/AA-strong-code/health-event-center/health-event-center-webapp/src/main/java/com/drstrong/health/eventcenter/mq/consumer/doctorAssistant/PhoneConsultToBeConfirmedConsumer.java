package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.drstrong.health.common.mq.ConsultConfirmedCreateEventMqMsg;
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
@RocketMQMessageListener(topic = "${cure.phone.consult.reservation.confirm.topic}", consumerGroup = "${cure.phone.consult.reservation.confirm.group}")
public class PhoneConsultToBeConfirmedConsumer implements RocketMQListener<ConsultConfirmedCreateEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ConsultConfirmedCreateEventMqMsg consultConfirmedCreateEventMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【处方待购数量失效工单】---请求体：{}", consultConfirmedCreateEventMqMsg.getMessageId(), consultConfirmedCreateEventMqMsg);
        doctorAssistantFeignClient.consultReservationToBeConfirmedCreateEvent(consultConfirmedCreateEventMqMsg);
        log.info("【{}】---【处方待购数量失效工单】---消费成功", consultConfirmedCreateEventMqMsg.getMessageId());
    }
}
