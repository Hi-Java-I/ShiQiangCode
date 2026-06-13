package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CreateUnderConsultationWaitForReplyBacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 创建问诊待回复待办
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.create.privatechat.underConsultationWaitForReply.backlog.topic}",
        consumerGroup = "${doctor.assistant.create.privatechat.underConsultationWaitForReply.backlog.group}")
@Slf4j
public class HandeleUnderConsultationWaitForReplyBacklogConsumer implements RocketMQListener<CreateUnderConsultationWaitForReplyBacklogMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(CreateUnderConsultationWaitForReplyBacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建问诊待回复待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.handleUnderConsultationWaitForReplyBacklog(message);
        log.info("【{}】---【创建问诊待回复待办】---消费成功", message.getMessageId());
    }

}
