package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.base.DealPrivateChatWorkOrderFlagMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处理私聊工单标记
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.deal.privatechat.workorder.flag.topic}",
        consumerGroup = "${doctor.assistant.deal.privatechat.workorder.flag.group}")
@Slf4j
public class DealPrivateChatWorkOrderFlagConsumer implements RocketMQListener<DealPrivateChatWorkOrderFlagMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(DealPrivateChatWorkOrderFlagMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理私聊工单标记】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.dealPrivateChatWorkOrderFlag(message);
        log.info("【{}】---【处理私聊工单标记】---消费成功", message.getMessageId());
    }

}
