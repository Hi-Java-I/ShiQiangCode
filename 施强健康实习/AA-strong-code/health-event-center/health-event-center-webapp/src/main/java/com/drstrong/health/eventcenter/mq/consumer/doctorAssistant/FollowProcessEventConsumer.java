package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowUpReminderSubTaskMqMsg;
import com.drstrong.health.common.mq.WorkOrderAutoCompleteMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处理私聊工单标记
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.followup.process.topic}",
        consumerGroup = "${doctor.assistant.followup.process.group}")
@Slf4j
public class FollowProcessEventConsumer implements RocketMQListener<FollowUpReminderSubTaskMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(FollowUpReminderSubTaskMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建复诊提醒工单日志】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.followupRemindSubTask(message);
        log.info("【{}】---【创建复诊提醒工单日志】---消费成功", message.getMessageId());
    }

}
