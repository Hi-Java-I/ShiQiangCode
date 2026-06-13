package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendHealthInfoMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 健康信息延时消息消费者
 *
 * @author zkp
 * @since 2022/12/07
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.health.info.delay.topic}", consumerGroup = "${patient.health.info.delay.group}")
public class HealthInfoDelayMessageConsumer implements RocketMQListener<SendHealthInfoMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(SendHealthInfoMqMsg msg) {
        log.info("【{}】---【patient服务】---【健康信息延时消息回调发送】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        patientFeignClient.sendHealthInfo(msg);
        log.info("【{}】---【健康信息延时消息回调发送】---消费成功", msg.getMessageId());
    }
}
