package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.base.AllocateOneWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @version 1.0
 * @title AllocateOneWorkOrderConsumer
 * @description
 * @create 2023/11/15
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.allocate.one.workorder.topic}",
        consumerGroup = "${doctor.assistant.allocate.one.workorder.group}")
@Slf4j
public class AllocateOneWorkOrderConsumer implements RocketMQListener<AllocateOneWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(AllocateOneWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【分配一条工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.allocateOneWorkOrder(message);
        log.info("【{}】---【分配一条工单】---消费成功", message.getMessageId());
    }

}
