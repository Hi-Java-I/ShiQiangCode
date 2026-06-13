package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.OrderAutoCheckEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @ClassName: OrderAutoCheckListener
 * @Author:fant
 * @Description: 订单自动审核，父子订单状态均需要修改
 * @Date:Create in 14:54 2021/12/21
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.auto.check.topic}", consumerGroup = "${order.auto.check.consumer.group}")
@Slf4j
public class OrderAutoCheckConsumer implements RocketMQListener<OrderAutoCheckEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(OrderAutoCheckEvent message) {
        log.info("【{}】---【order服务】---【订单自动审核】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderAutoCheck(message);
        log.info("【{}】---【订单自动审核】---消费成功", message.getMessageId());
    }
}
