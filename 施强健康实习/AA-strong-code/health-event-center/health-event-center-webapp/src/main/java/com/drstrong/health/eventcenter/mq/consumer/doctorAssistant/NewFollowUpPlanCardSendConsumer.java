package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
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
 * 发放疗效跟踪卡片事件
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.plan.card.send.topic}", consumerGroup = "${doctor.assistant.plan.card.send.group}")
public class NewFollowUpPlanCardSendConsumer implements RocketMQListener<SendNewFollowUpPlanCardEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SendNewFollowUpPlanCardEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发放疗效跟踪卡片事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.sendNewFollowUpPlanCardEvent(message);
        log.info("【{}】---【发放疗效跟踪卡片事件】---消费成功", message.getMessageId());
    }

}
