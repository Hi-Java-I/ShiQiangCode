package com.drstrong.health.consumer.controller;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import com.drstrong.health.consumer.domain.UrlTrans;
import com.drstrong.health.consumer.domain.mongo.ChatRecord;
import com.drstrong.health.consumer.mq.service.ConsumerMqService;
import com.drstrong.health.consumer.mq.service.Impl.ConsumerMqServiceImpl;
import com.drstrong.health.consumer.service.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

@ApiIgnore
@RestController
@RequestMapping("/consumer/test")
@Slf4j
public class TestController {

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    ConsumerMqService consumerMqService;

    @Autowired
    ConsumerMqServiceImpl mqServiceImpl;

    @GetMapping("/helloMq")
    public String helloMq() {
        // 发送mq处理图片视频文件的下载和上传  七牛云
        BaseMessage mqMsg = new BaseMessage();
        mqMsg.setContent("就。。。。测一下嘛");
        mqMessageHandler.sendMsg("testTopic", null, mqMsg);
        return "ok";
    }


    @GetMapping("/testWorkOrder")
    public String testWorkOrder(String from,String to) {
        ChatRecord chatRecord = new ChatRecord();
        chatRecord.setFrom(from);
        chatRecord.setTo(to);
        consumerMqService.sendMessageEfficacyTracking(chatRecord);
        return "ok";
    }

    @PostMapping("/afterSend")
    public void afterSend(@RequestBody String message){
        consumerMqService.afterSend(message);
    }
}
