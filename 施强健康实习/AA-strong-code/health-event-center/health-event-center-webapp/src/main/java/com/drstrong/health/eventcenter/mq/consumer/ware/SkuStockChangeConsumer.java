package com.drstrong.health.eventcenter.mq.consumer.ware;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.ware.WareFeignClient;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "ware", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${sku.stock.change.topic}", consumerGroup = "${sku.stock.change.consumer.group}", consumeMode = ConsumeMode.ORDERLY)
public class SkuStockChangeConsumer implements RocketMQListener<OrderUpdateSkuStockMqEvent> {

    @Autowired
    private WareFeignClient wareFeignClient;

    @Override
    public void onMessage(OrderUpdateSkuStockMqEvent message) {
        log.info("【{}】---【ware服务】---【库存扣减】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        wareFeignClient.updateSkuStock(message);
        log.info("【{}】---【库存扣减】---消费成功", message.getMessageId());
    }
}
