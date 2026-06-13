package com.drstrong.health.order.mq;

import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.mq.model.event.OrderAutoCheckEvent;
import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName: OrderAutoCheckHandler
 * @Author:fant
 * @Description: 15min订单支付后自动审核通过的延时队列处理
 * @Date:Create in 11:12 2021/12/21
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderAutoCheckDelayHandler extends BaseMqMessageHandler {

    @Resource
    private DelayMqProducer delayMqProducer;
    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private OrderConfig orderConfig;

    /**
     * 发送订单自动审核消息：订单支付成功之后，需要发送订单自动审核的消息
     * @param orderSn 订单编号
     */
    public void sendOrderAutoCheck(String orderSn) {
        OrderAutoCheckEvent orderAutoCheckEvent = new OrderAutoCheckEvent(orderSn);
        delayMqProducer.sendDelay(mqTopicConfig.getOrderAutoCheckTopic(), mqTopicConfig.getOrderAutoCheckTag(), orderAutoCheckEvent, orderConfig.getAutoCheckDelayTime());
        log.info("发送订单自动审核消息成功，订单编号为：{}", orderSn);
    }

    public void sendOrderAutoCheckByDelayTime(String orderSn, Integer delayTime) {
        OrderAutoCheckEvent orderAutoCheckEvent = new OrderAutoCheckEvent(orderSn);
        delayMqProducer.sendDelay(mqTopicConfig.getOrderAutoCheckTopic(), mqTopicConfig.getOrderAutoCheckTag(), orderAutoCheckEvent, delayTime);
        log.info("发送补偿订单自动审核消息成功，订单编号为：{}", orderSn);
    }
}
