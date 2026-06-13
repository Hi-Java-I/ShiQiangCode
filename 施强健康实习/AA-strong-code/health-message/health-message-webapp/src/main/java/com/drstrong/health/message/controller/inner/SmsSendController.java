package com.drstrong.health.message.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;
import com.drstrong.health.message.remote.api.sms.SmsSendApi;
import com.drstrong.health.message.service.sms.ISmsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2024/10/24 15:28
 */
@RestController
@RequestMapping("/inner/sms")
public class SmsSendController implements SmsSendApi {
    @Resource
    private ISmsService smsService;

    @Override
    public Result<SendSmsResponse> sendSms(SendSmsRequest sendSmsRequest) {
        return smsService.sendSms(sendSmsRequest);
    }
}
