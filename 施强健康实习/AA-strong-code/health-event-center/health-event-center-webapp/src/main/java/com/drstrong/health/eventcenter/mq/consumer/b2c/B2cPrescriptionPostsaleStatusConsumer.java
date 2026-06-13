package com.drstrong.health.eventcenter.mq.consumer.b2c;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PrescriptionPostsaleStatusMqMsg;
import com.drstrong.health.eventcenter.feign.b2c.B2cFeignClient;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;

import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;



@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "b2c", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${b2c.postsale.prescription-postsale-status.topic}", consumerGroup = "${b2c.postsale.prescription-postsale-status.group}")
public class B2cPrescriptionPostsaleStatusConsumer implements RocketMQListener<PrescriptionPostsaleStatusMqMsg> {

    @Autowired
    private B2cFeignClient b2cFeignClient;

    @Override
    public void onMessage(PrescriptionPostsaleStatusMqMsg message) {
        log.info("【{}】---【b2c服务】---【维护处方售后信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        b2cFeignClient.changePrescriptionPostsaleStatus(message);
        log.info("【{}】---【b2c服务】---【维护处方售后信息】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
