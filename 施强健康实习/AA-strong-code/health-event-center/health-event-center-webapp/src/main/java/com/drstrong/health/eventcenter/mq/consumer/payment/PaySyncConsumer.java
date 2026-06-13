package com.drstrong.health.eventcenter.mq.consumer.payment;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.payment.PaymentFeignClient;
import com.drstrong.health.payment.mq.model.PaySyncMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 同步支付信息消费者
 *
 * @author zkp
 * @date 2022/10/20
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "payment", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${payment.pay.sync.topic}", consumerGroup = "${payment.pay.sync.group}")
public class PaySyncConsumer implements RocketMQListener<PaySyncMqMsg> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public void onMessage(PaySyncMqMsg paySyncMqMsg) {
        log.info("【{}】---【payment服务】---【同步支付信息发送mq数据】---请求体：{}", paySyncMqMsg.getMessageId(), JSON.toJSONString(paySyncMqMsg));
        paymentFeignClient.syncPayInfo(paySyncMqMsg);
        log.info("【{}】---【payment服务】---【同步支付信息发送mq数据】---消费成功", paySyncMqMsg.getMessageId());
    }
}
