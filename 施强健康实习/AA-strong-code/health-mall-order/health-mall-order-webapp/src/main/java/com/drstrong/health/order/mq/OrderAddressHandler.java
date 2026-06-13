package com.drstrong.health.order.mq;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.mq.model.event.OrderAddressMongoEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class OrderAddressHandler extends BaseMqMessageHandler {
    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 同步收货地址信息到Mongo
     */
    public void sendOrderAddress(OrderReceiverDO orderReceiverDO) {
        if (Objects.isNull(orderReceiverDO)) {
            log.warn("OrderAddressHandler sendOrderAddress中OrderReceiverDO为空");
            return;
        }
        OrderAddressMongoEvent orderAddressMongoEvent = OrderAddressMongoEvent.builder()
                .orderReceiverDO(BeanUtil.copyProperties(orderReceiverDO, OrderInfoMongoDO.OrderReceiverMongoDO.class))
                .build();
        log.info("OrderInvoiceHandler sendOrderAddress, orderAddressMongoEvent={}", orderAddressMongoEvent);
        this.sendMsg(mqTopicConfig.getOrderAddressTopic(), mqTopicConfig.getOrderAddressTag(), orderAddressMongoEvent);
    }
}
