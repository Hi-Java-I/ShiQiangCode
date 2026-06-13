package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AiFollowupTaskSendPartitionMqMsg;
import com.drstrong.health.common.mq.SendNewFollowEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 生成复诊跟踪智能体
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${ai.followup.task.send.msg.topic:topId_ai_followup_task}",
        consumerGroup = "${ai.followup.task.send.msg.group:gId_ai_followup_task}")
@Slf4j
public class AiFollowupTaskSceneConsumer implements RocketMQListener<AiFollowupTaskSendPartitionMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(AiFollowupTaskSendPartitionMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建复诊跟踪智能体】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.createAiFollowupTaskScene(message);
        log.info("【{}】---【创建复诊跟踪智能体】---消费成功", message.getMessageId());
    }

}
