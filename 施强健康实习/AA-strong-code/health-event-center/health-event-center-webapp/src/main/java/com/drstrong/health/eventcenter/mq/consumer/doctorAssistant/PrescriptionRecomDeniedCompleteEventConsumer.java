package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.PrescriptionRecomDeniedCompleteMqMsg;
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
        selectorExpression = "${doctor.assistant.prescription_recom.denied.complete.event.tag}",
        consumerGroup = "${doctor.assistant.prescription_recom.denied.complete.event.group}")
public class PrescriptionRecomDeniedCompleteEventConsumer implements RocketMQListener<PrescriptionRecomDeniedCompleteMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PrescriptionRecomDeniedCompleteMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【推荐处方审核未通过完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.completePrescriptionRecomDenied(message);
        log.info("【{}】---【推荐处方审核未通过完成事件】---消费成功", message.getMessageId());
    }

}
