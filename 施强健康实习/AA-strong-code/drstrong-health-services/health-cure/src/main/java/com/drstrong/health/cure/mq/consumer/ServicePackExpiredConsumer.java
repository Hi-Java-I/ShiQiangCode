//package com.drstrong.health.cure.mq.consumer;
//
//import com.drstrong.health.common.mq.ServicePackMqMsg;
//import com.drstrong.health.cure.mq.service.CureMqService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
///**
// * 服务30天增加服务剩余次数
// *
// * @author xialiang
// * @Description
// * @date Created in 20:22 2021/9/13
// */
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.service-pack-status-expired-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.service-pack-status-expired}")
//@Slf4j
//public class ServicePackExpiredConsumer implements RocketMQListener<ServicePackMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    /**
//     * 1. 消费消息，将数据直接置为已过期
//     *
//     * @param msg
//     */
//    @Override
//    public void onMessage(ServicePackMqMsg msg) {
//        cureMqService.servicePackExpired(msg);
//    }
//}
