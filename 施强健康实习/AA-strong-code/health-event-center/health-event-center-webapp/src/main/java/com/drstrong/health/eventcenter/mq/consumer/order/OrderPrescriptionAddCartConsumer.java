package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAddCartMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 中药添加购物车 consumer
 * @author zkp
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.prescription.add-cart-topic}", consumerGroup = "${order.prescription.add-cart-group}")
@Slf4j
public class OrderPrescriptionAddCartConsumer implements RocketMQListener<PrescriptionAddCartMqMsg> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(PrescriptionAddCartMqMsg message) {
        log.info("【{}】---【order服务】---【添加购物车】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.addCart(message);
        log.info("【{}】---【添加购物车】---消费成功", message.getMessageId());
    }
}
