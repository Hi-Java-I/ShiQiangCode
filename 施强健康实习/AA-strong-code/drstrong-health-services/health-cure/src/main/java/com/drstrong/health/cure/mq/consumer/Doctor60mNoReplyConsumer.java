//package com.drstrong.health.cure.mq.consumer;
//
//
//import com.drstrong.health.common.mq.ConsultCureMqMsg;
//import com.drstrong.health.cure.mq.service.CureMqService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
///**
// * mq消费者
// * 问诊开始后，处理医生60分钟未回复，通知医助：医生未响应患者的问诊
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.doctor-60m-no-reply-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.doctor-60m-no-reply}")
//@Slf4j
//public class Doctor60mNoReplyConsumer implements RocketMQListener<ConsultCureMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
//        cureMqService.doctor60mNoReply(consultCureMqMsg);
//    }
//}
