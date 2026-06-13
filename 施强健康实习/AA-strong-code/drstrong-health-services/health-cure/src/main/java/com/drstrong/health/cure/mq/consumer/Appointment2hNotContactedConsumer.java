//package com.drstrong.health.cure.mq.consumer;
//
//import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
//import com.drstrong.health.cure.mq.service.CureMqService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
///**
// * 超过2h预约单未联系
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/4/18
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.appointment_2h_not_contacted}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.appointment_2h_not_contacted}")
//@Slf4j
//public class Appointment2hNotContactedConsumer implements RocketMQListener<DoctorAssistantMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
//        cureMqService.appointment2hNotContacted(doctorAssistantMqMsg);
//    }
//}
//
