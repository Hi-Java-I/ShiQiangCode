package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/25
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.recom.5h.stauts.judge.topic}",
        consumerGroup = "${recommend.recom.5h.stauts.judge.group}")
public class Recom5hStatusJudgeConsumer implements RocketMQListener<RecomStatusJudgeMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value(value = "${doctor.assistant.work.order.event.topic}")
    private String workOrderEventTopic;

    @Value(value = "${doctor.assistant.prescription.not.pay.event.for.doctorAssistant.tag}")
    private String prescriptionNotPayEventTag;

    @Override
    public void onMessage(RecomStatusJudgeMqMsg mqMsg) {
        log.info("【{}】---【recommend服务】---【处方5h状态判断处理】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        boolean sendFlag = recommendFeignClient.checkIsSendCreateEvent(mqMsg);
        if (sendFlag) {
            //处方状态正常且没有被购买，发送MQ至医助生成健管工单
            RecomStatusJudgeMqMsg recomStatusJudgeMqMsg = new RecomStatusJudgeMqMsg();
            recomStatusJudgeMqMsg.setRecomId(mqMsg.getRecomId());
            recomStatusJudgeMqMsg.setRecomSerialNumber(mqMsg.getRecomSerialNumber());
            recomStatusJudgeMqMsg.setPatientId(mqMsg.getPatientId());
            recomStatusJudgeMqMsg.setDoctorId(mqMsg.getDoctorId());
            recomStatusJudgeMqMsg.setPrescriptionStatus(mqMsg.getPrescriptionStatus());
            mqMessageHandler.sendMsg(workOrderEventTopic, prescriptionNotPayEventTag, recomStatusJudgeMqMsg);
        }
        log.info("【{}】---【处方5h状态判断处理】---消费成功", mqMsg.getMessageId());
    }

}
