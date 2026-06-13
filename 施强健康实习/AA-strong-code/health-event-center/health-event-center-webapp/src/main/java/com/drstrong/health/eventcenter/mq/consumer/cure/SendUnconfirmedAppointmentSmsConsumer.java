package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendCureSmsMqSms;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2025/1/3 15:53
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.cure.send.unconfirmed.appointment.sms.topic}", consumerGroup = "${health.cure.send.unconfirmed.appointment.sms.group}")
public class SendUnconfirmedAppointmentSmsConsumer implements RocketMQListener<SendCureSmsMqSms> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(SendCureSmsMqSms message) {
        log.info("【{}】---【health-cure服务】---【预约单未确认短信提醒】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.sendUnconfirmedAppointmentSms(message);
        log.info("【{}】---【预约单未确认短信提醒】---消费成功", message.getMessageId());
    }
}
