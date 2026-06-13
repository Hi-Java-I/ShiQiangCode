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
// * 处理患者1小时未支付
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.patient-1h-no-paid}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.patient-1h-no-paid}")
//@Slf4j
//public class Patient1hNoPaidConsumer implements RocketMQListener<ConsultCureMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
//        cureMqService.patient1hNoPaid(consultCureMqMsg);
//    }
//}
