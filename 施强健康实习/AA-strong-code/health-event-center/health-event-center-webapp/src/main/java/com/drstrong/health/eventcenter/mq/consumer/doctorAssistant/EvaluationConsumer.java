package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.EvaluationPushMqMsg;
import com.drstrong.health.common.mq.ToBeReceivedInvalidEventMqMsg;
import com.drstrong.health.common.mq.WorkCompleteMsg;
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
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.evaluation.topic}", consumerGroup = "${doctor.assistant.work.order.evaluation.group}")
public class EvaluationConsumer implements RocketMQListener<EvaluationPushMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(EvaluationPushMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【满意度评价卡片逻辑】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.pushEvaluation(message);
        log.info("【{}】---【满意度评价卡片逻辑】---消费成功", message.getMessageId());
    }

}
