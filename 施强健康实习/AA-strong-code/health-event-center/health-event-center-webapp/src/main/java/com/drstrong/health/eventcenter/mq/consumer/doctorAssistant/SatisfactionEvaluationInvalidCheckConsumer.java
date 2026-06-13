package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SatisfactionEvaluationInvalidCheckMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.satisfaction.evaluation.invalid.check.topic}",
        consumerGroup = "${doctor.assistant.satisfaction.evaluation.invalid.check.group}")
@Slf4j
public class SatisfactionEvaluationInvalidCheckConsumer implements RocketMQListener<SatisfactionEvaluationInvalidCheckMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SatisfactionEvaluationInvalidCheckMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【检查满意度评价】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.satisfactionEvaluationCheck(message);
        log.info("【{}】---【检查满意度评价】---消费成功", message.getMessageId());
    }

}
