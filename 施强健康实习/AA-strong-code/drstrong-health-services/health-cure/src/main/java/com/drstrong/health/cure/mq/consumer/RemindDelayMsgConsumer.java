//package com.drstrong.health.cure.mq.consumer;
//
//import com.drstrong.health.common.mq.ConsultRemindMqMsg;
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
// * 提醒延时消息
// *
// * @author lx
// * @date 2022/4/18 11:23
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.remind-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.remind-delay-msg}")
//@Slf4j
//public class RemindDelayMsgConsumer implements RocketMQListener<ConsultRemindMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(ConsultRemindMqMsg msg) {
//        cureMqService.remindDelayMsg(msg);
//    }
//}
