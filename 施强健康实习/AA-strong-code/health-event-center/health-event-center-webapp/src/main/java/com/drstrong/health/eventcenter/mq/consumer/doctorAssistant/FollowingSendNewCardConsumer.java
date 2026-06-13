package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendNewFollowEventMqMsg;
import com.drstrong.health.common.mq.workOrder.base.DealPrivateChatWorkOrderFlagMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 发送疗效跟踪卡片
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${followup.send.new.followingCard.topic}",
        consumerGroup = "${followup.send.new.followingCard.group}")
@Slf4j
public class FollowingSendNewCardConsumer implements RocketMQListener<SendNewFollowEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SendNewFollowEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发送疗效跟踪卡片】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.sendNewFollowingCard(message);
        log.info("【{}】---【发送疗效跟踪卡片】---消费成功", message.getMessageId());
    }

}
