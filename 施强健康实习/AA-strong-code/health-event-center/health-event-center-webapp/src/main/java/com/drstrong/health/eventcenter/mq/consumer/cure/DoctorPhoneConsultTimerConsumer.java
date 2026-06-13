package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorPhoneConsultTimerMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 医生电话问诊计时消费者
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:52 2025/11/12
 * @description ：医生电话问诊计时消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.doctor.phone.consult.timer.topic}", consumerGroup = "${cure.doctor.phone.consult.timer.group}")
public class DoctorPhoneConsultTimerConsumer implements RocketMQListener<DoctorPhoneConsultTimerMsg> {
    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(DoctorPhoneConsultTimerMsg message) {
        log.info("【{}】---【cure服务】---【医生电话问诊计时】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.triggerDoctorPhoneConsultTimer(message);
        log.info("【{}】---【医生电话问诊计时】---消费成功", message.getMessageId());
    }
}
