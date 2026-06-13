package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Deprecated
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${doctor.assistant.prescription.not.pay.event.for.doctorAssistant.tag}",
        consumerGroup = "${doctor.assistant.prescription.not.pay.event.for.doctorAssistant.group}")
public class PrescriptionNotPayEventConsumerForDoctorAssistant implements RocketMQListener<RecomStatusJudgeMqMsg> {
    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(RecomStatusJudgeMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【待购工单生成事件-for-doctorAssistant】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        log.error("此consumer 已经废弃 PrescriptionNotPayEventConsumerForDoctorAssistant");
        log.info("【{}】---【待购工单生成事件-for-doctorAssistant】---消费成功", message.getMessageId());
    }
}
