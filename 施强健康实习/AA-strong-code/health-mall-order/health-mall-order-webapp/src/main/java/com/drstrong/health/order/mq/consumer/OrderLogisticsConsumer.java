package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.mq.model.event.LogisticsOrderMongoEvent;
import com.drstrong.health.order.mq.OrderLogisticsHandler;
import com.yomahub.tlog.core.mq.TLogMqConsumerProcessor;
import com.yomahub.tlog.core.mq.TLogMqWrapBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @see OrderLogisticsHandler
 * @author liuqiuyi
 * @date 2022/9/1 11:12
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.logistics.topic}", consumerGroup = "${order.logistics.consumer.group}")
@Slf4j
public class OrderLogisticsConsumer implements RocketMQListener<TLogMqWrapBean<LogisticsOrderMongoEvent>> {

    @Autowired
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    @Override
    public void onMessage(TLogMqWrapBean<LogisticsOrderMongoEvent> tLogMqWrapBean) {
        TLogMqConsumerProcessor.process(tLogMqWrapBean, t -> onMessage(tLogMqWrapBean.getT()));
    }

    public void onMessage(LogisticsOrderMongoEvent logisticsOrderMongoEvent) {
        log.info("OrderLogisticsConsumer logisticsOrderMongoEvent={}", logisticsOrderMongoEvent);
        Long updateResult = wholeOrderInfoMongoDAO.updateByLogisticsOrderMongoDO(logisticsOrderMongoEvent.getLogisticsOrderMongoDO());
        log.info("OrderLogisticsConsumer updateResult={}", updateResult);
    }

}
