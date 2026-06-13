package com.drstrong.health.message.remote.api.sms;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author: zsy
 * @Date: 2024/10/24 14:10
 */
@FeignClient(name = "health-message", path = "/inner/sms")
public interface SmsSendApi {

    @PostMapping("/sendSms")
    Result<SendSmsResponse> sendSms(@RequestBody SendSmsRequest sendSmsRequest);

}
