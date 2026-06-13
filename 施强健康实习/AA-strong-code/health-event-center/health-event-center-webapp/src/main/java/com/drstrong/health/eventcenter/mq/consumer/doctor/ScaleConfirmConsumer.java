package com.drstrong.health.eventcenter.mq.consumer.doctor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.doctor.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 量表发送，患者未填写确认
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctor", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.scale.to.completed.tag}", consumerGroup = "${doctor.scale.to.completed.group}")
public class ScaleConfirmConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【doctor服务】---【量表发送，患者未填写确认】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorFeignClient.scaleConfirm(doctorAssistantMqMsg);
        log.info("【{}】---【量表发送，患者未填写确认】---消费成功", doctorAssistantMqMsg.getMessageId());
    }
}
