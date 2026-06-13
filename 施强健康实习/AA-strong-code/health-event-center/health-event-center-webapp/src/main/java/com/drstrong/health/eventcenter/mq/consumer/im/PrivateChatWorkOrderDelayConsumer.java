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
 * @author liping
 * @since 2022/10/11
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${consumer.private-chat.work-order.delay.topic}",
        selectorExpression = "${consumer.private-chat.work-order.delay.tag}",
        consumerGroup = "${consumer.private-chat.work-order.delay.group}")
public class PrivateChatWorkOrderDelayConsumer implements RocketMQListener<PrivateChatWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrivateChatWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【私聊生成BD工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.privateChatWorkOrderDelay(message);
        log.info("【{}】---【私聊生成BD工单事件】---消费成功", message.getMessageId());
    }

}
