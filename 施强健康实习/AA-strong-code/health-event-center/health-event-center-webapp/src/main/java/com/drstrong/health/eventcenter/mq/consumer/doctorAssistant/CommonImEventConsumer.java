package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CommonImEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${doctor.assistant.send.event.topic}",
        selectorExpression = "${doctor.assistant.work.order.im.event.tag}",
        consumerGroup = "${doctor.assistant.work.order.im.event.group}"
)
public class CommonImEventConsumer implements RocketMQListener<CommonImEventMqMsg> {
    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(CommonImEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【IM消息事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.commonImEventMqMsg(message);
        log.info("【{}】---【IM消息事件】---消费成功", message.getMessageId());
    }
}
