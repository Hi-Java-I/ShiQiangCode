package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.drstrong.health.common.mq.PrescriptionPurchaseNumReminderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * bd处方待购数量生成工单
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.prescription.wait.purchase.num.topic:topId_prescription_wait_purchase_num}",
        consumerGroup = "${doctor.assistant.prescription.wait.purchase.num.group:group_prescription_wait_purchase_num}")
public class PrescriptionWaitPurchaseNumCreateConsumer implements RocketMQListener<PrescriptionPurchaseNumReminderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrescriptionPurchaseNumReminderMqMsg prescriptionPurchaseNumReminderMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【处方待购数量提醒工单】---请求体：{}", prescriptionPurchaseNumReminderMqMsg.getMessageId(), prescriptionPurchaseNumReminderMqMsg);
        doctorAssistantFeignClient.createPrescriptionWaitPurchaseNum(prescriptionPurchaseNumReminderMqMsg);
        log.info("【{}】---【处方待购数量提醒工单】---消费成功", prescriptionPurchaseNumReminderMqMsg.getMessageId());
    }
}
