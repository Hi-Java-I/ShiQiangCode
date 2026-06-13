package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.consumer.privatechat.assistant.workorder.topic}",
        consumerGroup = "${doctor.assistant.consumer.privatechat.assistant.workorder.group}")
public class PrivateChatAssistantWorkOrderConsumer implements RocketMQListener<PrivateChatWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【直接创建患者私聊健管工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.privateChatWorkOrderCreateRightNow(message);
        log.info("【{}】---【直接创建患者私聊健管工单】---消费成功", message.getMessageId());
    }

}
