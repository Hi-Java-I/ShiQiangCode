package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.Order30MinNoPayEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * <p>
 * </p>
 *订单30min未支付发送公众号消息
 * @author zkp
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.30.min.no.pay.topic}",
        consumerGroup = "${order.30.min.no.pay.consumer.group}")
public class Order30MinNoPayConsumer implements RocketMQListener<Order30MinNoPayEvent> {

    @Autowired
    OrderFeignClient orderFeignClient;


    @Override
    public void onMessage(Order30MinNoPayEvent message) {
        log.info("【{}】---【order服务】---【订单30min未支付发送公众号消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.order30MinNoPay(message);
        log.info("【{}】---【订单30min未支付发送公众号消息】---消费成功", message.getMessageId());
    }
}
