package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.RefundToConfirmMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/12/6
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.refund.invalid.event.tag}",
        consumerGroup = "${doctor.assistant.refund.invalid.event.group}")
public class RefundInvalidEventConsumer implements RocketMQListener<RefundToConfirmMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(RefundToConfirmMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【售后单取消退款待确认工单失效事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.REFUND_INVALID_EVENT);
        request.setRequest(message);
        doctorAssistantFeignClient.sendEventHandle(request);
        log.info("【{}】---【售后单取消退款待确认工单失效事件】---消费成功", message.getMessageId());
    }

}