//package com.drstrong.health.cure.mq.consumer.event;
//
//import com.drstrong.health.common.mq.ConsultRemindEventMqMsg;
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
// * 提醒事件mq
// *
// * @author lx
// * @date 2022/4/14 17:23
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.remind-event}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.remind-event}")
//@Slf4j
//public class RemindEventConsumer implements RocketMQListener<ConsultRemindEventMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(ConsultRemindEventMqMsg msg) {
//        cureMqService.remindEvent(msg);
//    }
//}
