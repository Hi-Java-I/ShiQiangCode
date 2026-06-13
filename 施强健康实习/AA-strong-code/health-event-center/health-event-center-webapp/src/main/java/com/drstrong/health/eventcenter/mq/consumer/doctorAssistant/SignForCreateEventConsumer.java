package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.RequireMedicationWorkOrderMsg;
import com.drstrong.health.common.mq.SignForCreateMqMsg;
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
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.sign.create.event.tag}",
        consumerGroup = "${doctor.assistant.sign.create.event.group}")
public class SignForCreateEventConsumer implements RocketMQListener<SignForCreateMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;
    @Override
    public void onMessage(SignForCreateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【签收工单创建事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.signForCreateMqMsg(message);
        log.info("【{}】---【签收工单创建事件】---消费成功", message.getMessageId());
    }
}
