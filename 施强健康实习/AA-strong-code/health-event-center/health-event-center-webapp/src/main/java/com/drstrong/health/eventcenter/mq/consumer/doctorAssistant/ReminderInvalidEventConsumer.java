package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.ReminderInvalidEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 复诊提醒失效事件
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.send.event.topic}", selectorExpression = "${reminder.invalid.event.tag}", consumerGroup = "${reminder.invalid.event.group}")
public class ReminderInvalidEventConsumer implements RocketMQListener<ReminderInvalidEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ReminderInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【复诊提醒失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.REMINDER_INVALID_EVENT);
        request.setRequest(message);
        doctorAssistantFeignClient.sendEventHandle(request);
        log.info("【{}】---【复诊提醒失效事件】---消费成功", message.getMessageId());
    }
}
