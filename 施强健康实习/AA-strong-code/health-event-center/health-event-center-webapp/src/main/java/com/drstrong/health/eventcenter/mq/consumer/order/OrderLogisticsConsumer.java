package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.LogisticsOrderMongoEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liuqiuyi
 * @date 2022/9/1 11:12
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.logistics.topic}", consumerGroup = "${order.logistics.consumer.group}")
@Slf4j
public class OrderLogisticsConsumer implements RocketMQListener<LogisticsOrderMongoEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(LogisticsOrderMongoEvent message) {
        log.info("【{}】---【order服务】---【更新物流信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.orderLogistics(message);
        log.info("【{}】---【更新物流信息】---消费成功", message.getMessageId());
    }


}
