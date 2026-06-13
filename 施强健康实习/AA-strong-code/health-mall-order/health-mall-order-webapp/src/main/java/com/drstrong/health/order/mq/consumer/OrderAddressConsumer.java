package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.mq.model.event.OrderAddressMongoEvent;
import com.drstrong.health.order.mq.OrderAddressHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @see OrderAddressHandler
 * @author liuqiuyi
 * @date 2022/9/1 11:11
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.address.topic}", consumerGroup = "${order.address.consumer.group}")
@Slf4j
public class OrderAddressConsumer implements RocketMQListener<OrderAddressMongoEvent> {

    @Autowired
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    @Override
    public void onMessage(OrderAddressMongoEvent orderAddressMongoEvent) {
        log.info("OrderAddressConsumer orderAddressMongoEvent={}", orderAddressMongoEvent);
        Long updateResult = wholeOrderInfoMongoDAO.updateByOrderAddressMongoDO(orderAddressMongoEvent.getOrderReceiverMongoDO());
        log.info("OrderAddressConsumer updateResult={}", updateResult);
    }
}
