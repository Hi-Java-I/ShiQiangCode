package com.drstrong.health.eventcenter.mq.consumer.doctor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.eventcenter.feign.doctor.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2025/5/19 16:58
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctor", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.doctor.rocketmq.patient.case.info.update.read.topic}", consumerGroup = "${bs.doctor.rocketmq.patient.case.info.update.read.group}")
public class PatientCaseInfoReadConsumer implements RocketMQListener<CommonMqMsg> {

    @Resource
    private DoctorFeignClient doctorFeignClient;

    @Override
    public void onMessage(CommonMqMsg message) {
        log.info("【{}】---【doctor服务】---【医生团队分享病例已读】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorFeignClient.doctorTeamRead(message);
        log.info("【{}】---【医生团队分享病例已读】---消费成功", message.getMessageId());
    }

}