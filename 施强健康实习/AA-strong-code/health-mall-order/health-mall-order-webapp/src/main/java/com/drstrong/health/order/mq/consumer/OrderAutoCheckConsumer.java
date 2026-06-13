package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.mq.model.event.OrderAutoCheckEvent;
import com.drstrong.health.order.service.IOrderService;
import com.naiterui.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.order.utils.RedisKeyUtils.HEALTH_MALL_ORDER;

/**
 * @ClassName: OrderAutoCheckListener
 * @Author:fant
 * @Description: 订单自动审核，父子订单状态均需要修改
 * @Date:Create in 14:54 2021/12/21
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.auto.check.topic}", consumerGroup = "${order.auto.check.consumer.group}")
@Slf4j
public class OrderAutoCheckConsumer implements RocketMQListener<OrderAutoCheckEvent> {




    @Resource
    private IOrderService orderService;

    @Override
    public void onMessage(OrderAutoCheckEvent orderAutoCheckEvent) {
        log.info("start consume autoCheckEvent:[{}]", orderAutoCheckEvent);
        if (null == orderAutoCheckEvent) {
            log.error("autoCheckEvent:ConsultMqMsg is null");
            return;
        }
        String orderSn = orderAutoCheckEvent.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        //系统自动审核通过
        orderService.autoCheck(orderSn, null);
        log.info("end consume autoCheckEvent,ConsultMqMsg:[{}]", orderAutoCheckEvent);
    }
}
