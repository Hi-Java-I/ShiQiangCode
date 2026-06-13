package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2025/5/14 21:36
 * 刷新医生待办透穿消息
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.rocketmq.topic.refresh.doctor.tasks}", consumerGroup = "${doctor.assistant.rocketmq.group.refresh.doctor.tasks}")
public class BacklogRefreshConsumer implements RocketMQListener<BacklogMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(BacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【刷新医生待办透穿消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.refreshDoctorTasks(message);
        log.info("【{}】---【刷新医生待办透穿消息】---消费成功", message.getMessageId());
    }

}