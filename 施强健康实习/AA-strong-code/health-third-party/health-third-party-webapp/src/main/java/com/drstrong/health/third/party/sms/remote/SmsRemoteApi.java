package com.drstrong.health.third.party.sms.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author: zsy
 * @Date: 2024/10/16 20:16
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, url = "${feign.url.doctor.assistant}", configuration = RouteFeignHeaderConfig.class)
public interface SmsRemoteApi {

    @Route(callbackType = RouteConstant.CALLBACK_TYPE_HUAWEI_SMS_RESULT)
    @PostMapping("/sms-info/callback")
    Result<Void> callBackSmsInfo(@RequestBody RouteCallbackRequest<SmsInfoCallBackRequest> request);
}
