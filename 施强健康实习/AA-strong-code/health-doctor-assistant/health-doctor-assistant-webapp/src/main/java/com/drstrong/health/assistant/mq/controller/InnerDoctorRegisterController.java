package com.drstrong.health.assistant.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.MsgReadNotifyMqMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @ClassName: 医生注册工单
 * @Description:
 * @Author: yaofeng
 * @create: 2024-07-18 14:54
 **/
@RestController
@RequestMapping("/inner/doctor/register")
@Slf4j
public class InnerDoctorRegisterController {

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    /**
     * 创建医助工单
     *
     * @param request
     * @return com.drstrong.health.common.model.Result
     * @date 2024/7/19 11:36
     **/
    @PostMapping("send-to-assistant")
    public Result sendWorkOrderToAssistant(@RequestBody CreateDoctorRegisterOrderRequest request) {
        log.info("接收到创建监管工单请求 请求参数={}", JSON.toJSONString(request));
        return workOrderEventParent.sendWorkOrderToAssistant(request);
    }

    /**
     * 关闭工单
     *
     * @param request
     * @return com.drstrong.health.common.model.Result
     * @date 2024/7/19 11:36
     **/
    @PostMapping("close-order")
    public Result close(@RequestBody MsgReadNotifyMqMsg request) {
        log.info("接收到关闭工单请求 请求参数={}", JSON.toJSONString(request));
        return workOrderEventParent.closeWorkOrder(request);
    }
}
