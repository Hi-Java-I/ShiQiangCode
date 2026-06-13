package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.mq.model.event.OrderInvoiceMongoEvent;
import com.drstrong.health.order.mq.OrderInvoiceHandler;
import com.yomahub.tlog.core.mq.TLogMqConsumerProcessor;
import com.yomahub.tlog.core.mq.TLogMqWrapBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @see OrderInvoiceHandler
 * @author liuqiuyi
 * @date 2022/9/1 11:14
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.invoice.topic}", consumerGroup = "${order.invoice.consumer.group}")
@Slf4j
public class OrderInvoiceConsumer implements RocketMQListener<TLogMqWrapBean<OrderInvoiceMongoEvent>> {

    @Autowired
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    @Override
    public void onMessage(TLogMqWrapBean<OrderInvoiceMongoEvent> tLogMqWrapBean) {
        TLogMqConsumerProcessor.process(tLogMqWrapBean, t -> onMessage(tLogMqWrapBean.getT()));
    }

    public void onMessage(OrderInvoiceMongoEvent orderInvoiceMongoEvent) {
        log.info("OrderInvoiceConsumer OrderInvoiceMongoEvent={}", orderInvoiceMongoEvent);
        Long updateResult = wholeOrderInfoMongoDAO.updateByOrderInvoiceMongoDO(orderInvoiceMongoEvent.getOrderInvoiceMongoDO());
        log.info("OrderInvoiceConsumer updateResult={}", updateResult);
    }
}
