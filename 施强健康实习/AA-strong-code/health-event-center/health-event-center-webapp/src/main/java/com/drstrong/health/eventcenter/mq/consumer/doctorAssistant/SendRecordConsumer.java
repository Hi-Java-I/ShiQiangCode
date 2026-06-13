package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendPatientDiseaseMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 医助帮助患者发起付费问诊，患者付费后，需要发送就医记录至群聊中
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/3
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.send.msg.topic}", selectorExpression = "${doctor.assistant.patient.pay.for.assistant.help.consult.tag}", consumerGroup = "${doctor.assistant.send.msg.group}")
public class SendRecordConsumer implements RocketMQListener<SendPatientDiseaseMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SendPatientDiseaseMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【发送就医记录至群聊中】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.sendRecord(message);
        log.info("【{}】---【发送就医记录至群聊中】---消费成功", message.getMessageId());
    }
}
