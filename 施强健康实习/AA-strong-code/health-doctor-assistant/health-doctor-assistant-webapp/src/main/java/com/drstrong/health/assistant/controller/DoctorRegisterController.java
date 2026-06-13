package com.drstrong.health.assistant.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @ClassName: 医生注册工单
 * @Description:
 * @Author: yaofeng
 * @create: 2024-07-18 14:54
 **/
@RestController
@RequestMapping("/doctor/register")
@Slf4j
public class DoctorRegisterController {

    @Resource
    private WorkOrderEventParent workOrderEventParent;
    /**
     * 创建bd工单
     *
     * @param request
     * @return com.drstrong.health.common.model.Result
     * @date 2024/7/19 11:36
     **/
    @PostMapping("send-to-bd")
    public Result sendWorkOrderToBd(@RequestBody CreateDoctorRegisterOrderRequest request) {
        log.info("接收到创建BD工单请求 请求参数={}", JSON.toJSONString(request));
        return workOrderEventParent.sendWorkOrderToBd(request);
    }
}
