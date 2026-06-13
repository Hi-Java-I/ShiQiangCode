package com.drstrong.health.order.mq;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 订单库存确认处理发送消息
 *
 * @Author xieYueFeng
 * @Date 2022/08/23/17:51
 */
@Slf4j
@Service
public class OrderStackHandler extends BaseMqMessageHandler {
    @Resource
    private MqTopicConfig mqTopicConfig;

    public void sendOrderStockMessage(OrderUpdateSkuStockMqEvent orderUpdateSkuStockMqEvent) {
        if (null == orderUpdateSkuStockMqEvent || null == orderUpdateSkuStockMqEvent.getSkuStockQuantityBO()) {
            return;
        }
        String topic = mqTopicConfig.getOrderStockChangeTopic();
        log.info("sendMsg start ,topic:[{}], content:[{}]", topic, orderUpdateSkuStockMqEvent);
        String hashKey = orderUpdateSkuStockMqEvent.getSkuStockQuantityBO().getSkuCode();
        this.sendHashMessage(topic, orderUpdateSkuStockMqEvent, hashKey);
    }

    public void sendOrderStockMessage(List<OrderUpdateSkuStockMqEvent> orderUpdateSkuStockMqEventList) {
        if (CollectionUtil.isEmpty(orderUpdateSkuStockMqEventList)) {
            return;
        }
        String topic = mqTopicConfig.getOrderStockChangeTopic();
        for (OrderUpdateSkuStockMqEvent updateSkuStockMqEvent : orderUpdateSkuStockMqEventList) {
            String hashKey = updateSkuStockMqEvent.getSkuStockQuantityBO().getSkuCode();
            log.info("sendMsg start ,topic:[{}], content:[{}]", topic, updateSkuStockMqEvent);
            this.sendHashMessage(topic, updateSkuStockMqEvent, hashKey);
        }
    }

}
