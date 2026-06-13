package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.OrderInvoiceMongoEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2022/9/1 11:14
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.invoice.topic}", consumerGroup = "${order.invoice.consumer.group}")
@Slf4j
public class OrderInvoiceConsumer implements RocketMQListener<OrderInvoiceMongoEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(OrderInvoiceMongoEvent message) {
        log.info("【{}】---【order服务】---【更新发票信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderInvoice(message);
        log.info("【{}】---【更新发票信息】---消费成功", message.getMessageId());
    }


}
