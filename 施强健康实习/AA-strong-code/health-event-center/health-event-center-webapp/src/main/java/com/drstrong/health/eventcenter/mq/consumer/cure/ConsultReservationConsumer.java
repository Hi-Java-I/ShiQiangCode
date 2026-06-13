package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultReservationInfoMqMsg;
import com.drstrong.health.common.mq.DoctorPhoneConsultTimerMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 咨询预约提醒
 *
 * @author ：zhangzhenwu
 * @version ：1.0.0
 * @date ：Created in 10:52 2025/11/17
 * @description
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.consult.reservation.remind.topic}", consumerGroup = "${cure.consult.reservation.remind.group}")
public class ConsultReservationConsumer implements RocketMQListener<ConsultReservationInfoMqMsg> {
    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ConsultReservationInfoMqMsg message) {
        log.info("【{}】---【cure服务】---【咨询预约提醒】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.consultReservationRemind(message);
        log.info("【{}】---【咨询预约提醒】---消费成功", message.getMessageId());
    }
}
