package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.OrderAutoCancelEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @ClassName: OrderAutoCancelConsumer
 * @Author:fant
 * @Description: 订单自动取消的消费对象
 * @Date:Create in 17:16 2021/12/21
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.auto.cancel.topic}", consumerGroup = "${order.auto.cancel.consumer.group}")
@Slf4j
public class OrderAutoCancelConsumer implements RocketMQListener<OrderAutoCancelEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(OrderAutoCancelEvent message) {
        log.info("【{}】---【order服务】---【订单自动取消】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderAutoCancel(message);
        log.info("【{}】---【订单自动取消】---消费成功", message.getMessageId());
    }

}
