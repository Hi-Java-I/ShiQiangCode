package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CompletePrescriptionAuditMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description 协定方待审核工完成MQ
 * @since 2024/10/18
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.prescription.audit.complete.event.topic}",
        selectorExpression = "${doctor.assistant.prescription.audit.complete.event.tag}",
        consumerGroup = "${doctor.assistant.prescription.audit.complete.event.group}")
public class PrescriptionAuditCompleteEventCousumerForBD implements RocketMQListener<CompletePrescriptionAuditMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(CompletePrescriptionAuditMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【协定方待审核工单完成事件-for-bd】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.completePrescriptionAudit(message);
        log.info("【{}】---【协定方待审核工单完成事件-for-bd】---消费成功", message.getMessageId());
    }

}
