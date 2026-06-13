package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @ClassName: InvalidPrescriptionConsumer
 * @Author:fant
 * @Description: 处方作废消费者（作废的处方，需要处理其相关的订单数据）
 * @Date:Create in 15:35 2022/8/20
 * @version: v2.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${prescription.mall.invalid-topic}",
        consumerGroup = "${prescription.mall.invalid-group}")
public class InvalidPrescriptionConsumer implements RocketMQListener<PrescriptionInvalidMqMsg> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(PrescriptionInvalidMqMsg message) {
        log.info("【{}】---【order服务】---【处方作废】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderFeignClient.invalidPrescription(message);
        log.info("【{}】---【处方作废】---消费成功", message.getMessageId());
    }



}
