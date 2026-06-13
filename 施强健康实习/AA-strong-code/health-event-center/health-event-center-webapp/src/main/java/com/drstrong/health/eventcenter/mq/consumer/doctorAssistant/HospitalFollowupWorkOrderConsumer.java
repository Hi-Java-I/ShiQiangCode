package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.HospitalFollowSendPartitionMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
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
@RocketMQMessageListener(topic = "${doctor.assistant.hospital.followup.require.topic}", consumerGroup = "${doctor.assistant.hospital.followup.require.group}")
public class HospitalFollowupWorkOrderConsumer implements RocketMQListener<HospitalFollowSendPartitionMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(HospitalFollowSendPartitionMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【合作医院获取每日随访任务工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.buildHospitalFollowWorkOrder(message);
        log.info("【{}】---【合作医院获取每日随访任务工单事件】---消费成功", message.getMessageId());
    }

}
