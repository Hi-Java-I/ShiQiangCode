package com.drstrong.health.third.party.sms.plus;

import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.sms.remote.SmsRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 华为云短信回调远程接口封装
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:46 2024/10/11
 * @Description：华为云短信回调远程接口封装
 * @Modified By：
 */
@Component
@Slf4j
public class HuaweiSmsRemotePlusService {

    @Resource
    private SmsRemoteApi smsRemoteApi;

    public void smsCallback(SmsInfoCallBackRequest request) {
        try {
            RouteCallbackRequest<SmsInfoCallBackRequest> routeCallbackRequest = new RouteCallbackRequest();
            routeCallbackRequest.setRequest(request);
            routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HUAWEI_SMS_RESULT);
            smsRemoteApi.callBackSmsInfo(routeCallbackRequest);
        } catch (Exception e) {
            log.error("处理华为云短信回调异常", e);
            throw new BusinessException("处理华为云短信回调异常");
        }
    }
}
