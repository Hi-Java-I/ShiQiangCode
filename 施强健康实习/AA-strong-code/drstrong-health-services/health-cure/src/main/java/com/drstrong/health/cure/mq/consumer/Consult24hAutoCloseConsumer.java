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
// * 问诊正式开始后，如果医生不主动关闭，24小时后自动关闭
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.consult-24h-auto-close}")
//@Slf4j
//public class Consult24hAutoCloseConsumer implements RocketMQListener<ConsultCureMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
//        cureMqService.consult24hAutoClose(consultCureMqMsg);
//    }
//}
