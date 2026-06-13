package com.drstrong.health.eventcenter.mq.consumer.payment;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.payment.PaymentFeignClient;
import com.drstrong.health.payment.mq.model.PayQueryMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 查询支付结果消费者
 *
 * @author zkp
 * @date 2022/10/20
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "payment", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${payment.pay.query.topic}", consumerGroup = "${payment.pay.query.group}")
public class PayQueryConsumer implements RocketMQListener<PayQueryMqMsg> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public void onMessage(PayQueryMqMsg payQueryMqMsg) {
        log.info("【{}】---【payment服务】---【查询支付结果发送mq数据】---请求体：{}", payQueryMqMsg.getMessageId(), JSON.toJSONString(payQueryMqMsg));
        paymentFeignClient.payQuery(payQueryMqMsg);
        log.info("【{}】---【payment服务】---【查询支付结果发送mq数据】---消费成功", payQueryMqMsg.getMessageId());
    }
}
