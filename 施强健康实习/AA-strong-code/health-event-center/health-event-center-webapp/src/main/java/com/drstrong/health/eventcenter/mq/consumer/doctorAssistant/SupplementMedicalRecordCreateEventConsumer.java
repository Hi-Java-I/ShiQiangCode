package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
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
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.supplement.medicalRecord.topic}",
        consumerGroup = "${doctor.assistant.supplement.medical.record.create.event.group}")
public class SupplementMedicalRecordCreateEventConsumer implements RocketMQListener<SupplementMedicalRecordCreateMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SupplementMedicalRecordCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【补充诊疗记录工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.createSupplementMedicalRecord(message);
        log.info("【{}】---【补充诊疗记录工单创建事件】---消费成功", message.getMessageId());
    }

}
