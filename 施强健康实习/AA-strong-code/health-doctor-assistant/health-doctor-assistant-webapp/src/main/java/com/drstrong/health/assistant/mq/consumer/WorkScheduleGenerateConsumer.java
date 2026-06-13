//package com.drstrong.health.assistant.mq.consumer;
//
//import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
//import com.drstrong.health.common.constant.MqConstant;
//import com.drstrong.health.common.mq.ScheduleGenerateMqMsg;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.topic.schedule}",
//        selectorExpression = MqConstant.TAGID_SCHEDULE_GENERATE,
//        consumerGroup = "${rocketmq.doctor.assistant.consumer-group.schedule.generate}")
//@Slf4j
//public class WorkScheduleGenerateConsumer implements RocketMQListener<ScheduleGenerateMqMsg> {
//
//    @Autowired
//    private DoctorAssistantMqService doctorAssistantMqService;
//
//    @Override
//    public void onMessage(ScheduleGenerateMqMsg message) {
//        doctorAssistantMqService.generateSchedule(message);
//    }
//}
