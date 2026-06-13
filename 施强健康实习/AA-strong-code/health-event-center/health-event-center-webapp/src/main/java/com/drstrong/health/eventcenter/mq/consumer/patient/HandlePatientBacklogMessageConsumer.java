package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.mq.PushBacklogNoticeMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description HandlePatientBacklogMessageConsumer
 * @since 2025/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.handle.backlog.topic}", consumerGroup = "${patient.handle.backlog.group}")
public class HandlePatientBacklogMessageConsumer implements RocketMQListener<PatientBacklogMqMsg> {

    @Resource
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("【{}】---【patient服务】---【处理患者待办】---请求体：{}", patientBacklogMqMsg.getMessageId(), JSON.toJSONString(patientBacklogMqMsg));
        patientFeignClient.handlePatientBacklog(patientBacklogMqMsg);
        log.info("【{}】---【处理患者待办】---消费成功", patientBacklogMqMsg.getMessageId());
    }
}
