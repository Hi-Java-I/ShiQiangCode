package com.drstrong.health.eventcenter.mq.consumer.b2c;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultOrderMqMsg;
import com.drstrong.health.eventcenter.feign.b2c.B2cFeignClient;
import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处方、订单记录维表数据
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/7/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "b2c", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${b2c.order.order-dept-info.topic}", consumerGroup = "${b2c.order.order-dept-info.group}")
public class OrderDeptInfoConsumer implements RocketMQListener<OrderHealthBdInfoEvent> {



    //b2c.order.order-dept-info.topic=OrderDeptTopic
    //b2c.order.order-dept-info.group=topicDeptConsumer

    @Autowired
    private B2cFeignClient b2cFeignClient;

    @Override
    public void onMessage(OrderHealthBdInfoEvent message) {
        log.info("【{}】---【b2c服务】---【处方、订单记录维表数据消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        b2cFeignClient.orderDeptInfo(message);
        log.info("【{}】---【处方、订单记录维表数据消息】---消费成功", message.getMessageId());
    }
}
