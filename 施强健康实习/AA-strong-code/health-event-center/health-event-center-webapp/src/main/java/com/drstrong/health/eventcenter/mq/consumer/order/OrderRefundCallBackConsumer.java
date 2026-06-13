package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.postsale.mq.model.RefundNotifyOrderMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 售后订单退款消息监听 维护支付状态
 * @createTime 2021/12/31 17:31
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.refund.call.back.topic}", selectorExpression = "${order.refund.call.back.tag}", consumerGroup = "${order.refund.call.back.consumer.group}")
public class OrderRefundCallBackConsumer implements RocketMQListener<RefundNotifyOrderMqEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(RefundNotifyOrderMqEvent message) {
        log.info("【{}】---【order服务】---【售后订单退款消息监听 维护支付状态】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderRefundCallBack(message);
        log.info("【{}】---【售后订单退款消息监听 维护支付状态】---消费成功", message.getMessageId());
    }
}
