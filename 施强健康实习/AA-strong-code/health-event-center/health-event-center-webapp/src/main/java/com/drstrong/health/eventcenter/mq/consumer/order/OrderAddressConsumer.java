package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.OrderAddressMongoEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liuqiuyi
 * @date 2022/9/1 11:11
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.address.topic}", consumerGroup = "${order.address.consumer.group}")
@Slf4j
public class OrderAddressConsumer implements RocketMQListener<OrderAddressMongoEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(OrderAddressMongoEvent message) {
        log.info("【{}】---【order服务】---【更新收货地址】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.updateOrderAddress(message);
        log.info("【{}】---【更新收货地址】---消费成功", message.getMessageId());
    }
}
