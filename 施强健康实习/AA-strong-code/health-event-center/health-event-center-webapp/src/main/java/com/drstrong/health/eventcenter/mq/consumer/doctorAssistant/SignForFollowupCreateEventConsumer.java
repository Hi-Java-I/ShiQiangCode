package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SignForFollowupCreateMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Deprecated
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.sign.followup.create.event.tag}",
        consumerGroup = "${doctor.assistant.sign.followup.create.event.group}")
public class SignForFollowupCreateEventConsumer implements RocketMQListener<SignForFollowupCreateMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;
    @Override
    public void onMessage(SignForFollowupCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【签收工单（复诊预约二期）创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.signForFollowupCreateMqMsg(message);
        log.info("【{}】---【签收工单（复诊预约二期）创建事件】---消费成功", message.getMessageId());
    }
}
