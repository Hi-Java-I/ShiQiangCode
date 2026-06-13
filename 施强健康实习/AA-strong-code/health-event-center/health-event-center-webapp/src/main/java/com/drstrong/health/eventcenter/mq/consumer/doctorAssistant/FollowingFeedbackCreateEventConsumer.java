package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.FollowingFeedbackCreateMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2024/11/8 9:53
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.assistant.followingFeedbackCreate.tag}", consumerGroup = "${doctor.assistant.followingFeedbackCreate.group}")
public class FollowingFeedbackCreateEventConsumer implements RocketMQListener<FollowingFeedbackCreateMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient assistantFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FollowingFeedbackCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成疗效反馈工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        assistantFeignClient.followingFeedbackCreate(message);
        log.info("【{}】---【生成疗效反馈工单】---消费成功", message.getMessageId());
    }
}