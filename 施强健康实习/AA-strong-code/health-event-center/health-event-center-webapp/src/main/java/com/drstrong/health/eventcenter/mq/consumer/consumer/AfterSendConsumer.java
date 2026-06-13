//package com.drstrong.health.eventcenter.mq.consumer.consumer;
//
//import com.alibaba.fastjson.JSON;
//import com.drstrong.health.common.mq.BaseMessage;
//import com.drstrong.health.eventcenter.feign.consumer.ConsumerFeignClient;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
//import org.apache.rocketmq.spring.core.RocketMQListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
///**
// * 消息发送后回调
// * 消息撤回处理
// * 保存聊天记录
// * 图片视频文件的处理  七牛云
// * 微信公众号 通知
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/8/3
// */
//@Slf4j
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "consumer", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${consumer.after.send.topic}", consumerGroup = "${consumer.after.send.group}")
//public class AfterSendConsumer implements RocketMQListener<BaseMessage> {
//
//    @Autowired
//    private ConsumerFeignClient consumerFeignClient;
//
//    @Override
//    public void onMessage(BaseMessage message) {
//        log.info("【{}】---【consumer服务】---【消息发送后回调】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
//        consumerFeignClient.afterSend(message);
//        log.info("【{}】---【消息发送后回调】---消费成功", message.getMessageId());
//    }
//}