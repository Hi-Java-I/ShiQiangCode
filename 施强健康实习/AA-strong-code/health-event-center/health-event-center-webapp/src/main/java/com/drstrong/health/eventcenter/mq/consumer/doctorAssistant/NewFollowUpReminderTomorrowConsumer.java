package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowUpReminderBdWorkOrderMqMsg;
import com.drstrong.health.common.mq.SendNewFollowUpPlanCardEventMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 复诊提醒bd工单创建
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.new.follow.up.reminder.tomorrow.send.topic}",
        consumerGroup = "${doctor.assistant.new.follow.up.reminder.tomorrow.send.group}")
public class NewFollowUpReminderTomorrowConsumer implements RocketMQListener<FollowUpReminderBdWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(FollowUpReminderBdWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【复诊提醒bd工单创建】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.sendNewFollowUpReminderTomorrowWorkOrder(message);
        log.info("【{}】---【复诊提醒bd工单创建】---消费成功", message.getMessageId());
    }

}
