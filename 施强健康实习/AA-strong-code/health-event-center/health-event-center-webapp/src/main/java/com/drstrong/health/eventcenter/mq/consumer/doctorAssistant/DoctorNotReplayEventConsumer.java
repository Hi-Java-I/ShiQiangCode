package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/25
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.doctor.not.replay.event.tag}",
        consumerGroup = "${doctor.assistant.doctor.not.replay.event.group}")
public class DoctorNotReplayEventConsumer implements RocketMQListener<ToBeReceivedCreateEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ToBeReceivedCreateEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【医生未接诊事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.DOCTOR_NO_REPLAY_CREATE_EVENT);
        request.setRequest(message);
        doctorAssistantFeignClient.sendEventHandle(request);
        log.info("【{}】---【医生未接诊事件】---消费成功", message.getMessageId());
    }

}