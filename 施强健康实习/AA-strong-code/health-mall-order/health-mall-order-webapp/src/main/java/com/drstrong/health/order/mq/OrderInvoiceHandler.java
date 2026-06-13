package com.drstrong.health.order.mq;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.mq.model.event.OrderInvoiceMongoEvent;
import com.drstrong.health.third.party.model.route.mq.ThirdPartyMappingMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @description: 同步订单发票信息 生产者
 * @author: Mars
 * @date: 2022/1/6 11:40
 */
@Slf4j
@Service
public class OrderInvoiceHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 同步发票信息到Mongo
     */
    public void sendOrderInvoice(OrderInvoiceDO orderInvoiceDO) {
        if (Objects.isNull(orderInvoiceDO)) {
            log.warn("OrderInvoiceHandler sendOrderInvoice中orderInvoiceDO为空");
            return;
        }
        OrderInvoiceMongoEvent orderInvoiceMongoEvent = OrderInvoiceMongoEvent.builder()
                .orderInvoiceDO(BeanUtil.copyProperties(orderInvoiceDO, OrderInfoMongoDO.OrderInvoiceMongoDO.class))
                .build();
        log.info("OrderInvoiceHandler sendOrderInvoice, orderInvoiceMongoEvent={}", orderInvoiceMongoEvent);
        this.sendMsg(mqTopicConfig.getOrderInvoiceTopic(), mqTopicConfig.getOrderInvoiceTag(), orderInvoiceMongoEvent);
    }

    public void sendInvoiceMapping(ThirdPartyMappingMqMsg thirdPartyMappingMqMsg) {
        if (Objects.isNull(thirdPartyMappingMqMsg)) {
            log.warn("OrderInvoiceHandler sendInvoiceMapping 中 thirdPartyMappingMqMsg为空");
            return;
        }
        this.sendMsg(mqTopicConfig.getThirdPartyMappingTopic(), null, thirdPartyMappingMqMsg);
    }
}
