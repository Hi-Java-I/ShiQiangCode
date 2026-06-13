package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.base.DaWorkOrderPoolDealMqMsg;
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
 * @title DealWaitingForWorkOrderConsumer
 * @description
 * @create 2023/11/15
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.deal.waitingforallot.workorder.topic}",
        consumerGroup = "${doctor.assistant.deal.waitingforallot.workorder.group}")
@Slf4j
public class DealWaitingForWorkOrderConsumer implements RocketMQListener<DaWorkOrderPoolDealMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(DaWorkOrderPoolDealMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理健管等待分配列表】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.dealWaitingForWorkOrder(message);
        log.info("【{}】---【处理健管等待分配列表】---消费成功", message.getMessageId());
    }

}
