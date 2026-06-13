package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.mq.model.event.OrderAutoCheckEvent;
import com.drstrong.health.order.remote.outer.plus.PayRemotePlusService;
import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.BeanUtils;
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
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.query.pay.topic}", consumerGroup = "${order.query.pay.consumer.group}")
@Slf4j
public class OrderQueryPayConsumer implements RocketMQListener<OrderAutoCheckEvent> {

    @Resource
    private PayRemotePlusService payRemotePlusService;

    @Resource
    private IOrderCombineService orderCombineService;


    @Override
    public void onMessage(OrderAutoCheckEvent orderAutoCheckEvent) {
        log.info("start consume orderAutoCheckEvent:[{}]", orderAutoCheckEvent);
        if (null == orderAutoCheckEvent) {
            log.error("orderAutoCheckEvent is null");
            return;
        }
        String orderSn = orderAutoCheckEvent.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        //只有待支付采取重新查询
        OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(orderSn);
        if(!OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderCombineDO.getOrderStatus())){
            return;
        }
        PayQueryResultBO payQueryResultBO = payRemotePlusService.payQuery(orderAutoCheckEvent.getOrderSn());
        PayNotifyBusinessMsg payNotifyBusinessMsg = new PayNotifyBusinessMsg();
        BeanUtils.copyProperties(payQueryResultBO, payNotifyBusinessMsg);
        orderCombineService.combinePayCallBack(payNotifyBusinessMsg);
    }
}
