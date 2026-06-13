package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.base.PatientReplyWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @version 1.0
 * @title PatientReplyWorkOrderConsumer
 * @description
 * @create 2023/11/15
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.patient.reply.workorder.topic}",
        consumerGroup = "${doctor.assistant.patient.reply.workorder.group}")
@Slf4j
public class PatientReplyWorkOrderConsumer implements RocketMQListener<PatientReplyWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PatientReplyWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理患者回复工单信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.updatePatientReplyWorkOrderRelation(message);
        log.info("【{}】---【处理患者回复工单信息】---消费成功", message.getMessageId());
    }

}
