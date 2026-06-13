package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.WorkOrderAutoCompleteMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 预约单状态变更事件
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.reserve.change.topic}", consumerGroup = "${doctor.assistant.reserve.change.group}")
public class CureWorkOrderChangeConsumer implements RocketMQListener<CureReserveChangeMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(CureReserveChangeMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【预约单状态变更事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.cureReserveChangeEvent(message);
        log.info("【{}】---【预约单状态变更事件】---消费成功", message.getMessageId());
    }

}
