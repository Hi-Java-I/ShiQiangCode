package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.common.mq.PostSaleFinishInvalidMedicationMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.rocketmq.topic.effectiveness-eval-invalid-event-topic}",
        selectorExpression = "${doctor.assistant.rocketmq.tag.effectiveness-eval-invalid-event-tag}",
        consumerGroup = "${doctor.assistant.rocketmq.group.effectiveness-eval-invalid-event-group}")
public class EffectivenessEvalInvalidEventConsumer implements RocketMQListener<PostSaleFinishInvalidMedicationMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient assistantFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(PostSaleFinishInvalidMedicationMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【疗效判定工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        assistantFeignClient.effectivenessEvalInvalidEvent(message);
        log.info("【{}】---【疗效判定工单失效事件】---消费成功", message.getMessageId());
    }
}
