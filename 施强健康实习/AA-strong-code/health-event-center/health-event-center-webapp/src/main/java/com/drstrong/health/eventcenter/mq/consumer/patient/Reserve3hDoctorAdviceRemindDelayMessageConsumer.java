package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ReserveDoctorAdviceRemindMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 复诊预约单状态变为待开方、已完成3h后发送医嘱提醒模板消息
 * @author liping
 * @since 2023/08/19
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.reserve-3h-doctor-advice-remind.topic}",
        consumerGroup = "${patient.reserve-3h-doctor-advice-remind.group}")
public class Reserve3hDoctorAdviceRemindDelayMessageConsumer implements RocketMQListener<ReserveDoctorAdviceRemindMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg) {
        log.info("【{}】---【patient服务】---【复诊预约单状态变为待开方、已完成3h后发送医嘱提醒模板消息】---请求体：{}", reserveDoctorAdviceRemindMqMsg.getMessageId(), JSON.toJSONString(reserveDoctorAdviceRemindMqMsg));
        patientFeignClient.buildAndSendReserveDoctorAdviceRemindMsg(reserveDoctorAdviceRemindMqMsg);
        log.info("【{}】---【复诊预约单状态变为待开方、已完成3h后发送医嘱提醒模板消息】---消费成功", reserveDoctorAdviceRemindMqMsg.getMessageId());
    }

}
