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
// * 处理图片视频文件的下载和上传七牛云
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/8/3
// */
//@Slf4j
//@Component
//@ConditionalOnProperty(prefix = "rocketMq", name = "consumer", havingValue = "true", matchIfMissing = true)
//@RocketMQMessageListener(topic = "${consumer.file.topic}", consumerGroup = "${consumer.file.group}")
//public class ImFileConsumer implements RocketMQListener<BaseMessage> {
//
//    @Autowired
//    private ConsumerFeignClient consumerFeignClient;
//
//    @Override
//    public void onMessage(BaseMessage message) {
//        log.info("【{}】---【consumer服务】---【处理图片视频文件的下载和上传七牛云】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
//        consumerFeignClient.imFile(message);
//        log.info("【{}】---【处理图片视频文件的下载和上传七牛云】---消费成功", message.getMessageId());
//    }
//}