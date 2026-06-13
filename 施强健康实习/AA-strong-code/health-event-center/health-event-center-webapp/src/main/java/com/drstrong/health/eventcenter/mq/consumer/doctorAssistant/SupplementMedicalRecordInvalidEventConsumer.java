package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordInvalidMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.supplement.medical.record.invalid.event.tag}",
        consumerGroup = "${doctor.assistant.supplement.medical.record.invalid.event.group}")
public class SupplementMedicalRecordInvalidEventConsumer implements RocketMQListener<SupplementMedicalRecordInvalidMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SupplementMedicalRecordInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【补充诊疗记录失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.invalidSupplementMedicalRecord(message);
        log.info("【{}】---【补充诊疗记录失效事件】---消费成功", message.getMessageId());
    }

}
