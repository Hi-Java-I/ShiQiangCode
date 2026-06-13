package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 对接乐桃生成工单
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/11
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.docking.event.topic}", consumerGroup = "${doctor.assistant.docking.event.group}")
public class DockingEventConsumer implements RocketMQListener<ChatRecordMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ChatRecordMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【对接乐桃生成工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.dockingEvent(message);
        log.info("【{}】---【对接乐桃生成工单】---消费成功", message.getMessageId());
    }

}
