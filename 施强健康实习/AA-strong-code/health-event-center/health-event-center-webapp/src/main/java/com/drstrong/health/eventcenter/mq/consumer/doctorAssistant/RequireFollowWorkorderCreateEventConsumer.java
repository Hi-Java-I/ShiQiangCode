package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.RequireFollowWorkOrderMqMsg;
import com.drstrong.health.common.mq.SendNewFollowUpPlanCardEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 创建需求跟踪工单事件
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.require.follow.workorder.topic}", consumerGroup = "${doctor.assistant.require.follow.workorder.group}")
public class RequireFollowWorkorderCreateEventConsumer implements RocketMQListener<RequireFollowWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(RequireFollowWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【创建需求跟踪工单事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.createRequireFollowWorkOrder(message);
        log.info("【{}】---【创建需求跟踪工单事件】---消费成功", message.getMessageId());
    }

}
