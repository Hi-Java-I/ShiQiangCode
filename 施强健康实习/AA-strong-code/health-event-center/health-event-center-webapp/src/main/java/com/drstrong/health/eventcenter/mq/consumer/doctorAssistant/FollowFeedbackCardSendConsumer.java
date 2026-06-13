package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendFollowFeedbackCardEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2024/11/11 11:03
 * 发放疗效反馈卡片事件
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.plan.card.send.follow.feedback.topic}", consumerGroup = "${doctor.assistant.plan.card.send.follow.feedback.group}")
public class FollowFeedbackCardSendConsumer implements RocketMQListener<SendFollowFeedbackCardEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SendFollowFeedbackCardEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发放疗效反馈卡片事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.sendFollowFeedbackCardEvent(message);
        log.info("【{}】---【发放疗效反馈卡片事件】---消费成功", message.getMessageId());
    }

}
