package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2025/5/14 21:36
 * 医生团队接诊代办
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.patient.rocketmq.topic.backlog.doctor.team.consult}",
        selectorExpression = "${bs.patient.rocketmq.tag.backlog.doctor.team.consult}", consumerGroup = "${bs.patient.rocketmq.group.backlog.doctor.team.consult}")
public class BacklogDoctorTeamConsultConsumer implements RocketMQListener<BacklogMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(BacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【医生团队接诊代办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.backlogDoctorTeamConsult(message);
        log.info("【{}】---【医生团队接诊代办】---消费成功", message.getMessageId());
    }

}