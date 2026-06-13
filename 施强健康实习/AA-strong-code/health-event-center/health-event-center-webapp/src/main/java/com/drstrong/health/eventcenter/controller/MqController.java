package com.drstrong.health.eventcenter.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.MsgReadNotifyMqMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.eventcenter.mq.MqMsg;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/4
 */
@Slf4j
@RestController
@RequestMapping("/mq")
public class MqController {

    @Autowired
    MqMessageHandler mqMessageHandler;
    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;
    @PostMapping("/send")
    public ResponseEntity<String> ping(@RequestBody MqMsg msg) {
        mqMessageHandler.sendMsg(msg.getTopic(), msg.getTags(), msg.getBaseMessage());
        return ResponseEntity.ok("send sucess!!");
    }
    @GetMapping("/testCreate")
    public ResponseEntity<String> testCreate(@RequestParam("groupId") String groupId,
                                             @RequestParam("doctorId") Long doctorId,
                                             @RequestParam("doctorUserId") Long doctorUserId){
        //创建工单
        log.info("测试医生注册工单创建");
        CreateDoctorRegisterOrderRequest request=new CreateDoctorRegisterOrderRequest();
        request.setDoctorId(doctorId);
        request.setDoctorUserId(doctorUserId);
        request.setDoctorName("彭程医生");
        request.setMessageGroupId(groupId);
        Result result = doctorAssistantFeignClient.sendWorkOrderToAssistant(request);
        log.info("接收到医助服务工单创建结果={}", JSON.toJSONString(result));
        return ResponseEntity.ok(result.getMsg());
    }
    @GetMapping("/testClose")
    public ResponseEntity<String> testClose(@RequestParam("msgId") Long msgId,
                                            @RequestParam("doctorId") Long doctorId){
        //关闭工单
        log.info("测试医生注册工单关闭");
        MsgReadNotifyMqMsg request=new MsgReadNotifyMqMsg();
        request.setMsgId(msgId);
        request.setIdentityType(1);
        request.setUcUserId(doctorId);
        Result close = doctorAssistantFeignClient.close(request);
        log.info("接收到医助服务工单创建结果={}", JSON.toJSONString(close));
        return ResponseEntity.ok(close.getMsg());
    }
}
