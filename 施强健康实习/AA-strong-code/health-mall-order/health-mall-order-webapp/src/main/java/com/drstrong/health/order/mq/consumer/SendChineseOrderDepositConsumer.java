package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.mq.model.event.ThirdStoreOrderEvent;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 中宝中药处方上传
 *
 * @author lsx
 * @since 2022/8/18
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.push.third.topic}", selectorExpression = "${order.push.third.tag}", consumerGroup = "${order.push.third.consumer.group}")
@Slf4j
public class SendChineseOrderDepositConsumer implements RocketMQListener<ThirdStoreOrderEvent> {

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    @Resource
    SupplierRemotePlusService supplierRemotePlusService;

    @Override
    public void onMessage(ThirdStoreOrderEvent message) {
        log.info("SendChineseOrderDepositListener orderAddressMongoEvent={}", message);
        List<String> orderSns = message.getOrderSns();
        // 获取子订单信息,按照供应商分组
        Map<Long, List<OrderDO>> orderByOrderParentSnToMap = orderSupplierOperateFactory.getOrderByOrderSnToMap(orderSns);
        Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(orderByOrderParentSnToMap.keySet());
        orderByOrderParentSnToMap.forEach((supplierId, orderDOList) -> {
            try {
                String supplierCode = supplierIdCodeMap.get(supplierId);
                orderSupplierOperateFactory.getOrderSupplierOperate(supplierCode).uploadOrder(orderDOList);
            } catch (Exception e) {
                log.error("调用供应商上传订单信息失败!!,订单编号为:{},供应商 id 为:{},异常信息为:{}", orderSns, supplierId, e);
            }
        });
    }
}
