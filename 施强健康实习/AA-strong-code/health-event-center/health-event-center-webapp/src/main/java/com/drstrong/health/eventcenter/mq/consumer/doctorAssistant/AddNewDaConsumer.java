package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 新增用户消费（医生助手）
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${doctor.assistant.user.register.notification.topic }"
        , consumerGroup = "${doctor.assistant.user.register.notification.group}"
        , consumeMode = ConsumeMode.CONCURRENTLY)
public class AddNewDaConsumer  implements RocketMQListener<UserMessage> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(UserMessage message) {
        log.info("【{}】---【doctor-assistant服务】---【新增医生助手事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.addNewDa(message);
        log.info("【{}】---【新增医生助手事件】---消费成功", message.getMessageId());
    }

}
