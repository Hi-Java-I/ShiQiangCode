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
// * 医生47小时内未接诊
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.doctor_not_accept_consult_after_47h}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.doctor_not_accept_consult_after_47h}")
//@Slf4j
//public class DoctorNotAcceptAfter47hConsumer implements RocketMQListener<ConsultCureMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
//        cureMqService.doctorNotAcceptAfter47h(consultCureMqMsg);
//    }
//}
