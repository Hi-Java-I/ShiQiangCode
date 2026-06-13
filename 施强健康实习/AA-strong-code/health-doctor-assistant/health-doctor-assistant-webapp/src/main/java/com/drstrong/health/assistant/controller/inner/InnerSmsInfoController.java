package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.SmsInfoListRequest;
import com.drstrong.health.assistant.model.request.SmsInfoPageRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.service.SendSmsService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/30 16:44
 * @Description:
 */
@RestController
@RequestMapping("/inner/sms-info")
public class InnerSmsInfoController {

    @Resource
    private ISmsInfoService smsInfoService;

    @Resource
    private SendSmsService sendSmsService;

    /**
     * 短信触达
     *
     * @param uniqueCode 唯一标识
     * @return
     */
    @GetMapping("/sms-reach")
    public Result smsReach(@RequestParam("uniqueCode") String uniqueCode) {
        smsInfoService.smsReach(uniqueCode);
        return Result.success();
    }

    @PostMapping("/sendSms")
    @ApiOperation(value = "发送短信")
    public Result<SmsResultVO> sendSms(@RequestBody @Valid SendSmsRequest sendSmsRequest) {
        SmsResultVO result = sendSmsService.sendSms(sendSmsRequest);
        return Result.success(result);
    }

    @GetMapping("/checkRead")
    @ApiOperation(value = "短信是否已读")
    public Result<Boolean> checkSmsRead(@RequestParam("smsId") String smsId) {
        Boolean result = sendSmsService.checkSmsRead(smsId);
        return Result.success(result);
    }

    @PostMapping("/smsList")
    @ApiOperation(value = "查询短信")
    public Result<List<SmsInfoResponse>> smsList(@RequestBody SmsInfoListRequest request) {
        return Result.success(sendSmsService.smsList(request));
    }
}
