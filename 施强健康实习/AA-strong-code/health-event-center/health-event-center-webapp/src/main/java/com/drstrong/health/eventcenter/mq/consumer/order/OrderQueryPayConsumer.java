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

import javax.annotation.Resource;

/**
 * @ClassName: OrderQueryPayConsumer
 * @Author:fant
 * @Description: 订单查询支付的消费者
 * @Date:Create in 20:34 2021/12/21
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.query.pay.topic}", consumerGroup = "${order.query.pay.consumer.group}")
@Slf4j
public class OrderQueryPayConsumer implements RocketMQListener<OrderAutoCheckEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(OrderAutoCheckEvent message) {
        log.info("【{}】---【order服务】---【查询支付状态】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderQueryPay(message);
        log.info("【{}】---【查询支付状态】---消费成功", message.getMessageId());
    }
}
