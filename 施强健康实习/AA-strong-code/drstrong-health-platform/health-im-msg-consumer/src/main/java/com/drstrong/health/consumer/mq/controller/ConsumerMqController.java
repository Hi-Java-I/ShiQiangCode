//package com.drstrong.health.consumer.mq.controller;
//
//import com.alibaba.fastjson.JSON;
//import com.drstrong.health.common.mq.BaseMessage;
//import com.drstrong.health.consumer.mq.service.ConsumerMqService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
///**
// * 事件中心回调Controller
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/8/2
// */
//@Slf4j
//@RestController
//@RequestMapping("/inner/mq/consumer")
//public class ConsumerMqController {
//
//    @Autowired
//    private ConsumerMqService consumerMqService;
//
//    /**
//     * 消息发送后回调
//     */
//    @PostMapping(value = "/afterSend")
//    public void afterSend(@RequestBody BaseMessage message) {
//        log.info("【{}】---【事件中心回调】---【消息发送后回调】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
//        consumerMqService.afterSend(message);
//    }
//
//    /**
//     * 处理图片视频文件的下载和上传七牛云
//     */
//    @PostMapping(value = "/imFile")
//    public void imFile(@RequestBody BaseMessage message) {
//        log.info("【{}】---【事件中心回调】---【处理图片视频文件的下载和上传七牛云】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
//        consumerMqService.imFile(message);
//    }
//}