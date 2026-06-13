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
//@RocketMQMessageListener(topic = "${health.cure.rocketmq.topic.service-pack-30days-reset-delay-msg}",
//        consumerGroup = "${health.cure.rocketmq.consumer-group.service-pack-30days-reset}")
//@Slf4j
//public class ServicePack30daysResetConsumer implements RocketMQListener<ServicePackMqMsg> {
//
//    @Autowired
//    private CureMqService cureMqService;
//
//    /**
//     * 1. 增加次数
//     * 2. 查询剩余时间是否小于30天，小于则不再发送延时消息，否则发送延时消息
//     *
//     * @param msg
//     */
//    @Override
//    public void onMessage(ServicePackMqMsg msg) {
//        cureMqService.servicePack30daysReset(msg);
//    }
//}
