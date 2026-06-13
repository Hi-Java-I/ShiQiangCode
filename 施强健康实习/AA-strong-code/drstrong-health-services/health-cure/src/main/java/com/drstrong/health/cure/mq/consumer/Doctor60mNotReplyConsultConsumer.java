//package com.drstrong.health.cure.mq.consumer;
//
//import com.drstrong.health.common.constant.MqConstant;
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
// * @author liping
// * @since 2022/1/5
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.doctor-assistant-work-order}",
//        selectorExpression = MqConstant.TAGID_DOCTOR_ASSISTANT_NO_REPLY_COMPLETE,
//        consumerGroup = "${health.cure.rocketmq.consumer-group.doctor-60m-no-reply-consult}")
//@Slf4j
//public class Doctor60mNotReplyConsultConsumer implements RocketMQListener<DoctorAssistantMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    @Override
//    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
//        cureMqService.doctor60mNotReplyConsult(doctorAssistantMqMsg);
//    }
//}
