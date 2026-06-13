package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAndCartUpdateMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 处方、购物车更新consumer
 * @author zkp
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.prescription-cart.update.topic}", consumerGroup = "${order.prescription-cart.update.group}")
@Slf4j
public class OrderPrescriptionAndCartUpdateConsumer implements RocketMQListener<PrescriptionAndCartUpdateMqMsg> {

    @Autowired
    private IShopCartFacade shopCartFacade;

    @Override
    public void onMessage(PrescriptionAndCartUpdateMqMsg mqMsg) {
        log.info("OrderPrescriptionAndCartUpdateConsumer start msg={}", mqMsg);

        if(Objects.isNull(mqMsg.getPrescriptionInfo()) || Objects.isNull(mqMsg.getOperateType())){
            log.info("OrderPrescriptionAndCartUpdateConsumer mas is null msg={}", mqMsg);
            return;
        }
        PrescriptionAndCartUpdateMqMsg.PrescriptionInfo prescriptionInfo = mqMsg.getPrescriptionInfo();
        Map<Integer, Set<Long>> prescriptionInfoMap = new HashMap<>();
        prescriptionInfoMap.put(prescriptionInfo.getType(), prescriptionInfo.getPrescriptionIds());

        shopCartFacade.clearCartAndUpdatePrescription(prescriptionInfoMap, mqMsg.getOperateType());
        log.info("OrderPrescriptionAndCartUpdateConsumer success msg={}", mqMsg);
    }
}
