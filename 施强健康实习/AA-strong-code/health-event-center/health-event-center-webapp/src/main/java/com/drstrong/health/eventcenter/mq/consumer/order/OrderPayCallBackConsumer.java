package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @ClassName: OrderPayCallBackConsumer
 * @Author:fant
 * @Description: 订单支付回调消费者
 * @Date:Create in 17:28 2021/12/28
 * @version: v1.0
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${pay.call.back.topic}", consumerGroup = "${pay.call.back.group}")
@Slf4j
public class OrderPayCallBackConsumer implements RocketMQListener<PayNotifyBusinessMsg> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(PayNotifyBusinessMsg message) {
        log.info("【{}】---【order服务】---【订单支付回调】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderPayCallBack(message);
        log.info("【{}】---【订单支付回调】---消费成功", message.getMessageId());
    }
}
