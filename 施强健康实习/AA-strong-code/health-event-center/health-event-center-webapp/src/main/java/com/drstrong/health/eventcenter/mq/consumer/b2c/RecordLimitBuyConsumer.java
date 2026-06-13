package com.drstrong.health.eventcenter.mq.consumer.b2c;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.b2c.B2cFeignClient;
import com.drstrong.health.order.mq.model.event.OrderLimitBuyCacheEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/16
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "b2c", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${b2c.record.limit.buy.topic}", consumerGroup = "${b2c.record.limit.buy.group}")
public class RecordLimitBuyConsumer implements RocketMQListener<OrderLimitBuyCacheEvent> {

    @Autowired
    private B2cFeignClient b2cFeignClient;

    @Override
    public void onMessage(OrderLimitBuyCacheEvent msg) {
        log.info("【{}】---【b2c服务】---【记录限购缓存】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        b2cFeignClient.recordLimitBuyCache(msg);
        log.info("【{}】---【记录限购缓存】---消费成功", msg.getMessageId());
    }
}
