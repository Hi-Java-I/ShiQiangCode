package com.drstrong.health.eventcenter.mq.consumer.payment;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.payment.PaymentFeignClient;
import com.drstrong.health.payment.mq.model.PayCallbackMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 中台、微信支付回调发送mq数据
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/4
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "payment", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${payment.pay.notify.topic}", consumerGroup = "${payment.pay.notify.group}")
public class PayNotifyConsumer implements RocketMQListener<PayCallbackMqMsg> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public void onMessage(PayCallbackMqMsg payCallbackMqMsg) {
        log.info("【{}】---【payment服务】---【中台、微信支付回调发送mq数据】---请求体：{}", payCallbackMqMsg.getMessageId(), JSON.toJSONString(payCallbackMqMsg));
        paymentFeignClient.payNotify(payCallbackMqMsg);
        log.info("【{}】---【中台、微信支付回调发送mq数据】---消费成功", payCallbackMqMsg.getMessageId());
    }
}
