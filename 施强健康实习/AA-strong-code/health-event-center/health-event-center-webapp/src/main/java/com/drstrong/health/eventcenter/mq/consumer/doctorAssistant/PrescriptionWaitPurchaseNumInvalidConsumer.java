package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.drstrong.health.common.mq.PrescriptionPurchaseNumInvalidMqMsg;
import com.drstrong.health.common.mq.PrescriptionPurchaseNumReminderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * bd处方待购数量失效工单
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.prescription.wait.purchase.num.invalid.topic:topId_prescription_wait_purchase_num_invalid}",
        consumerGroup = "${doctor.assistant.prescription.wait.purchase.num.invalid.group:group_prescription_wait_purchase_num_invalid}")
public class PrescriptionWaitPurchaseNumInvalidConsumer implements RocketMQListener<PrescriptionPurchaseNumInvalidMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrescriptionPurchaseNumInvalidMqMsg prescriptionPurchaseNumInvalidMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【处方待购数量失效工单】---请求体：{}", prescriptionPurchaseNumInvalidMqMsg.getMessageId(), prescriptionPurchaseNumInvalidMqMsg);
        doctorAssistantFeignClient.invalidPrescriptionWaitPurchaseNum(prescriptionPurchaseNumInvalidMqMsg);
        log.info("【{}】---【处方待购数量失效工单】---消费成功", prescriptionPurchaseNumInvalidMqMsg.getMessageId());
    }
}
