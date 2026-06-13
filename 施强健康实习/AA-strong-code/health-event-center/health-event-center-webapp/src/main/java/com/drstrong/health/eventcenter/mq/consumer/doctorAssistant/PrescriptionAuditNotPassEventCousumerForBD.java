package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PrescriptionAuditNotPassMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description 协定方待审核事件MQ
 * @since 2024/10/14
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.prescription.audit.not.pass.event.topic}",
        selectorExpression = "${doctor.assistant.prescription.audit.not.pass.event.tag}",
        consumerGroup = "${doctor.assistant.prescription.audit.not.pass.event.group}")
public class PrescriptionAuditNotPassEventCousumerForBD implements RocketMQListener<PrescriptionAuditNotPassMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrescriptionAuditNotPassMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【协定方医生审核未通过事件-for-bd】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.createPrescriptionAuditNotPass(message);
        log.info("【{}】---【协定方医生审核未通过事件-for-bd】---消费成功", message.getMessageId());
    }

}
