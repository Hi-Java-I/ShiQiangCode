//package com.drstrong.health.cure.mq.consumer;
//
//import com.drstrong.health.common.mq.CommonMqMsg;
//import com.drstrong.health.cure.mq.service.CureMqService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
///**
// * 患者24小时未评价问诊
// *
// * @author lx
// * @date 2022/4/18 11:23
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.patient-24h-not-evaluate-consult}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.patient-24h-not-evaluate-consult}")
//@Slf4j
//public class Patient24HourNotEvaluateConsultConsumer implements RocketMQListener<CommonMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(CommonMqMsg msg) {
//        cureMqService.patient24HourNotEvaluateConsult(msg);
//    }
//}
