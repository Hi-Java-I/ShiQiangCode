package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName: OrderPayCallBackConsumer
 * @Author:fant
 * @Description: 订单支付回调消费者
 * @Date:Create in 17:28 2021/12/28
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${pay.call.back.topic}", consumerGroup = "${pay.call.back.group}")
@Slf4j
public class OrderPayCallBackConsumer implements RocketMQListener<PayNotifyBusinessMsg> {
    @Resource
    private IOrderCombineService orderCombineService;

    @Override
    public void onMessage(PayNotifyBusinessMsg message) {
        log.info("start consume OrderPayCallBackConsumer:[{}]", message);
        if (null == message) {
            log.error("autoCheckEvent:PayNotifyBusinessMsg is null");
            return;
        }
        String combineOrderSn = message.getOrderSn();
        if (StringUtils.isBlank(combineOrderSn)) {
            log.error("combineOrderSn is blank,combineOrderSn:{}", combineOrderSn);
            return;
        }
        orderCombineService.combinePayCallBack(message);
    }
}
