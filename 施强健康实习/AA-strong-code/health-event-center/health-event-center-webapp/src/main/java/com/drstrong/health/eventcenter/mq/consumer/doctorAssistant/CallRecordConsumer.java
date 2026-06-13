package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CallRecordMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description CallRecordConsumer
 * @since 2024/11/23
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.call.record.topic}", selectorExpression = "${doctor.assistant.call.record.tag}", consumerGroup = "${doctor.assistant.call.record.group}")
public class CallRecordConsumer implements RocketMQListener<CallRecordMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(CallRecordMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【虚拟电话回调通知】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.callRecordCallBack(message);
        log.info("【{}】---【虚拟电话回调通知】---消费成功", message.getMessageId());
    }

}
