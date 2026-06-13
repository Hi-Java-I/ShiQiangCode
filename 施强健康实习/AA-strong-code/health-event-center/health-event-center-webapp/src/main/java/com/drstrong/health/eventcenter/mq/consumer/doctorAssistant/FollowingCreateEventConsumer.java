package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.eventcenter.feign.followup.FollowupFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Description 生成疗效跟踪(待跟进)工单 已废弃
 * @Date 2024/6/14
**/
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.assistant.followingCreate.tag}", consumerGroup = "${doctor.assistant.followingCreate.group}")
public class FollowingCreateEventConsumer implements RocketMQListener<FollowupPlanToBeConfirmedMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient assistantFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成疗效跟踪(待跟进)工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        assistantFeignClient.followingCreateEvent(message);
        log.info("【{}】---【生成疗效跟踪(待跟进)工单】---消费成功", message.getMessageId());
    }
}
