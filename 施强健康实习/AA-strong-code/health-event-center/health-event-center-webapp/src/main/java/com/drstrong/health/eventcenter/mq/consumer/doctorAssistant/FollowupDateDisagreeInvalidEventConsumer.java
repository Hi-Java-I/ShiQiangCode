package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmInvalidMqMsg;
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
        selectorExpression = "${doctor.assistant.followup.date.disagree.invalid.event.tag}",
        consumerGroup = "${doctor.assistant.followup.date.disagree.invalid.event.group}")
public class FollowupDateDisagreeInvalidEventConsumer implements RocketMQListener<FollowupDateDisagreeOrUnConfirmInvalidMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(FollowupDateDisagreeOrUnConfirmInvalidMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【复诊日期不同意工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.invalidFollowupDateDisagree(message);
        log.info("【{}】---【复诊日期不同意工单失效事件】---消费成功", message.getMessageId());
    }

}
