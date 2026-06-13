package com.drstrong.health.assistant.remote.api.sms;

import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.SmsInfoListRequest;
import com.drstrong.health.assistant.model.request.SmsInfoPageRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @author huangpeng
 * @description 短信信息远程内部接口
 * @since 2024/11/20
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner")
public interface SmsInfoRemoteInnerApi {

    @ApiOperation(value = "发送短信")
    @PostMapping("/sms-info/sendSms")
    Result<SmsResultVO> sendSms(@RequestBody @Valid SendSmsRequest sendSmsRequest);

    @GetMapping("/sms-info/checkRead")
    @ApiOperation(value = "短信是否已读")
    Result<Boolean> checkSmsRead(@RequestParam("smsId") String smsId);

    @ApiOperation(value = "获取短信列表")
    @PostMapping("/sms-info/smsList")
    Result<List<SmsInfoResponse>> smsList(@RequestBody SmsInfoListRequest request);
}
