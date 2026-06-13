package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.mq.model.event.OrderAutoCancelEvent;
import com.drstrong.health.order.service.IOrderCombineService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName: OrderAutoCancelConsumer
 * @Author:fant
 * @Description: 订单自动取消的消费对象
 * @Date:Create in 17:16 2021/12/21
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.auto.cancel.topic}", consumerGroup = "${order.auto.cancel.consumer.group}")
@Slf4j
public class OrderAutoCancelConsumer implements RocketMQListener<OrderAutoCancelEvent> {

    @Resource
    private IOrderCombineService orderCombineService;

    @Override
    public void onMessage(OrderAutoCancelEvent orderAutoCancelEvent) {
        log.info("start consume autoCancelEvent:[{}]", orderAutoCancelEvent);
        if (null == orderAutoCancelEvent) {
            log.error("autoCheckEvent is null");
            return;
        }
        String combineOrderSn = orderAutoCancelEvent.getCombineOrderSn();
        if (StringUtils.isBlank(combineOrderSn)) {
            log.error("combineOrderSn is blank,combineOrderSn:{}", combineOrderSn);
            return;
        }
        //系统自动取消
        orderCombineService.combineAutoCancel(combineOrderSn, null);
        log.info("end consume autoCheckEvent,ConsultMqMsg:[{}]", orderAutoCancelEvent);
    }

}
