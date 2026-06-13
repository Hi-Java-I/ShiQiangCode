package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import com.drstrong.health.order.service.IOrderInvalidPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName: InvalidPrescriptionConsumer
 * @Author:fant
 * @Description: 处方作废消费者（作废的处方，需要处理其相关的订单数据）
 * @Date:Create in 15:35 2022/8/20
 * @version: v2.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${prescription.mall.invalid-topic}",
        consumerGroup = "${prescription.mall.invalid-group}")
public class InvalidPrescriptionConsumer implements RocketMQListener<PrescriptionInvalidMqMsg> {

    @Resource
    private IOrderInvalidPrescriptionService orderInvalidPrescriptionService;



    @Override
    public void onMessage(PrescriptionInvalidMqMsg message) {
        log.info("Received InvalidPrescription message:{}", message);
        orderInvalidPrescriptionService.invalidPrescription(message);
    }


}
