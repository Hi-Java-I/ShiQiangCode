package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.assistant.newFollowingCreate.tag}", consumerGroup = "${doctor.assistant.newFollowingCreate.group}")
public class NewFollowingCreateEventConsumer implements RocketMQListener<FollowupPlanToBeConfirmedMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient assistantFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成新疗效跟踪工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        assistantFeignClient.newFollowingCreateEvent(message);
        log.info("【{}】---【生成新疗效跟踪工单】---消费成功", message.getMessageId());
    }
}
