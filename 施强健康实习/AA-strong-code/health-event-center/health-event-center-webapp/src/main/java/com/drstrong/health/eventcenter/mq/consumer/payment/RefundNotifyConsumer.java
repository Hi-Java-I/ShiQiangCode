package com.drstrong.health.eventcenter.mq.consumer.payment;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.payment.PaymentFeignClient;
import com.drstrong.health.payment.mq.model.RefundCallbackMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 微信退款回调发送mq数据
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/4
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "payment", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${payment.refund.notify.topic}", consumerGroup = "${payment.refund.notify.group}")
public class RefundNotifyConsumer implements RocketMQListener<RefundCallbackMqMsg> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public void onMessage(RefundCallbackMqMsg refundCallbackMqMsg) {
        log.info("【{}】---【payment服务】---【微信退款回调发送mq数据】---请求体：{}", refundCallbackMqMsg.getMessageId(), JSON.toJSONString(refundCallbackMqMsg));
        paymentFeignClient.refundNotify(refundCallbackMqMsg);
        log.info("【{}】---【微信退款回调发送mq数据】---消费成功", refundCallbackMqMsg.getMessageId());
    }
}
