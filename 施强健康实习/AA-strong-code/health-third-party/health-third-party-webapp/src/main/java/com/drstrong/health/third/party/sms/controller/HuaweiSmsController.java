package com.drstrong.health.third.party.sms.controller;

import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.sms.service.IHuaweiSmsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 华为云短信服务
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:40 2024/10/11
 * @Description：华为云短信服务
 * @Modified By：
 */
@RestController
@RequestMapping("/huawei-sms")
public class HuaweiSmsController {

    @Resource
    private IHuaweiSmsService huaweiSmsService;

    @PostMapping(value = "/callback",consumes = "application/x-www-form-urlencoded")
    public Result<Void> smsCallback(SmsInfoCallBackRequest request) {
        huaweiSmsService.smsCallback(request);
        return Result.success();
    }
}
