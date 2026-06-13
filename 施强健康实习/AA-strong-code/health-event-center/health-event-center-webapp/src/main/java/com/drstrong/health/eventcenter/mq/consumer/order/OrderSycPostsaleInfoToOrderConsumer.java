package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.postsale.mq.model.SycPostsaleInfoToOrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.bson.types.ObjectId;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.syc_postsale_info_to_order.topic}", consumerGroup = "${order.syc_postsale_info_to_order.consumer.group}", consumeMode = ConsumeMode.ORDERLY)
public class OrderSycPostsaleInfoToOrderConsumer  implements RocketMQListener<SycPostsaleInfoToOrderEvent> {
    @Autowired
    private OrderFeignClient orderFeignClient;
    @Override
    public void onMessage(SycPostsaleInfoToOrderEvent message) {
        log.info("【{}】---【order服务】---【同步订单更新售后信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.sycPostsaleInfoToOrder(message);
        log.info("【{}】---【order服务】---【同步订单更新售后信息】---消费成功", message.getMessageId());
    }
}
