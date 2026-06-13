package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.service.SendSmsService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @Author: zsy
 * @Date: 2024/10/9 12:00
 */
@RestController
@RequestMapping("/sendSms")
@Api(tags = "短信")
public class SendSmsController {

    @Resource
    private SendSmsService sendSmsService;

    @PostMapping("/sendSms")
    @ApiOperation(value = "发送短信")
    public Result<SmsResultVO> sendSms(@RequestBody @Valid SendSmsRequest sendSmsRequest) {
        SmsResultVO result = sendSmsService.sendSms(sendSmsRequest);
        return Result.success(result);
    }

    @GetMapping("/checkSmsRestrictions")
    @ApiOperation(value = "校验发送短信是否到达上限")
    public Result<SmsResultVO> checkSendSms(@RequestParam("ucUserId") Long ucUserId, @RequestParam("role") Integer role) {
        return Result.success(sendSmsService.checkSendSms(ucUserId, role));
    }

    @GetMapping("/cureSendSms")
    @ApiOperation(value = "更具预约单id发送短信")
    public Result<SmsResultVO> cureSendSms(@RequestParam("reserveId") Long reserveId, @RequestParam("workOrderId") Long workOrderId) {
        SmsResultVO result = sendSmsService.cureSendSms(reserveId, workOrderId);
        return Result.success(result);
    }

}
