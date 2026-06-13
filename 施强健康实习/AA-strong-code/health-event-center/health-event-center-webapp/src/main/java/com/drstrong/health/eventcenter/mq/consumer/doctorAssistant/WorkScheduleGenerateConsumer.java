package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScheduleGenerateMqMsg;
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
@RocketMQMessageListener(topic = "${doctor.assistant.schedule.topic}",
                         selectorExpression = "${doctor.assistant.schedule.generate.tag}",
                         consumerGroup = "${doctor.assistant.schedule.generate.group}")
public class WorkScheduleGenerateConsumer implements RocketMQListener<ScheduleGenerateMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ScheduleGenerateMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成日程】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.generateSchedule(message);
        log.info("【{}】---【生成日程】---消费成功", message.getMessageId());
    }
}
