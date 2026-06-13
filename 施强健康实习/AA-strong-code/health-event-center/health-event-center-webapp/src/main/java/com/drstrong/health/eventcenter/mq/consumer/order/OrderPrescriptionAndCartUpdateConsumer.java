package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAndCartUpdateMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处方、购物车更新consumer
 * @author zkp
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.prescription-cart.update.topic}", consumerGroup = "${order.prescription-cart.update.group}")
@Slf4j
public class OrderPrescriptionAndCartUpdateConsumer implements RocketMQListener<PrescriptionAndCartUpdateMqMsg> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(PrescriptionAndCartUpdateMqMsg message) {
        log.info("【{}】---【order服务】---【更新处方、购物车信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderPrescriptionAndCartUpdate(message);
        log.info("【{}】---【更新处方、购物车信息】---消费成功", message.getMessageId());
    }
}
