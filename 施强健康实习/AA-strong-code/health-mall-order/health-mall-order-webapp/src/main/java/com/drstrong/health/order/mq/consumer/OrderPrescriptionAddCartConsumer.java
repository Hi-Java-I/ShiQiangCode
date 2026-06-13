package com.drstrong.health.order.mq.consumer;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAddCartMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 中药添加购物车 consumer
 * @author zkp
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.prescription.add-cart-topic}", consumerGroup = "${order.prescription.add-cart-group}")
@Slf4j
public class OrderPrescriptionAddCartConsumer implements RocketMQListener<PrescriptionAddCartMqMsg> {

    @Autowired
    private IShopCartFacade shopCartFacade;

    @Override
    public void onMessage(PrescriptionAddCartMqMsg cartMqMsg) {
        log.info("OrderPrescriptionAddCartConsumer start msg={}", cartMqMsg);
        shopCartFacade.addChineseMedicationCart(BeanUtil.copyProperties(cartMqMsg, AddChineseMedicationCartRequest.class));
        log.info("OrderPrescriptionAddCartConsumer success msg={}", cartMqMsg);
    }
}
