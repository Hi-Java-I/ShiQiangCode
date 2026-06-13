package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.postsale.mq.model.AllReceivedNotifyOrderMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 售后订单退货消息监听 全部退货的状态维护
 * @createTime 2021/12/31 17:31
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.all.received.topic}",consumerGroup = "${order.all.received.consumer.group}")
public class OrderRefundGoodsCallBackConsumer implements RocketMQListener<AllReceivedNotifyOrderMqEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(AllReceivedNotifyOrderMqEvent message) {
        log.info("【{}】---【order服务】---【售后订单退货消息监听 全部退货的状态维护】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderRefundGoodsCallBack(message);
        log.info("【{}】---【售后订单退货消息监听 全部退货的状态维护】---消费成功", message.getMessageId());
    }
}
