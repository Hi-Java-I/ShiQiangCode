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

/**
 * @author xck
 * @since 2024/04/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${consumer.private-chat.work-order.doctor.delay.topic}",
        selectorExpression = "${consumer.private-chat.work-order.doctor.delay.tag}",
        consumerGroup = "${consumer.private-chat.work-order.doctor.delay.group}")
public class PrivateChatWorkOrderDoctorDelayConsumer implements RocketMQListener<PrivateChatWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【医生私聊生成BD工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.privateChatDoctorWorkOrderDelay(message);
        log.info("【{}】---【医生私聊生成BD工单事件】---消费成功", message.getMessageId());
    }

}
