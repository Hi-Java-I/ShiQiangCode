package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.HospitalFollowInvalidMqMsg;
import com.drstrong.health.common.mq.HospitalFollowSendPartitionMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 合作医院获取每日随访任务工单
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.hospital.followup.invalid.topic:topId_hospital_followup_invalid}", consumerGroup = "${doctor.assistant.hospital.followup.invalid.group:group_hospital_followup_invalid}")
public class HospitalFollowupWorkOrderInvalidConsumer implements RocketMQListener<HospitalFollowInvalidMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(HospitalFollowInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【合作医院随访任务工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.invalidHospitalFollowupWorkOrder(message);
        log.info("【{}】---【合作医院随访任务工单失效事件】---消费成功", message.getMessageId());
    }

}
