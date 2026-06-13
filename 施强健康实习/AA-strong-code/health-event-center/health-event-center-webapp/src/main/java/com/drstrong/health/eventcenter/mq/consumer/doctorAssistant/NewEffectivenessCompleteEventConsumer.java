package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendNewFollowUpPlanCardEventMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessCompleteMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 新疗效判定工单自动完成事件
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.rocketmq.topic.new-effectiveness-complete-event-topic}", consumerGroup = "${doctor.assistant.rocketmq.tag.new-effectiveness-complete-event-group}")
public class NewEffectivenessCompleteEventConsumer implements RocketMQListener<EffectivenessCompleteMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(EffectivenessCompleteMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【新疗效判定工单自动完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.effectivenessCompleteMqMsg(message);
        log.info("【{}】---【新疗效判定工单自动完成事件】---消费成功", message.getMessageId());
    }

}
