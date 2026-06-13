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
//import org.springframework.transaction.annotation.Transactional;
//
///**
// * mq消费者
// * 处理患者24小时未支付，自动取消问诊
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.patient-24h-no-paid-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.patient-24h-no-paid}")
//@Slf4j
//public class Patient24hNoPaidConsumer implements RocketMQListener<ConsultCureMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
//        cureMqService.patient24hNoPaid(consultCureMqMsg);
//    }
//}
