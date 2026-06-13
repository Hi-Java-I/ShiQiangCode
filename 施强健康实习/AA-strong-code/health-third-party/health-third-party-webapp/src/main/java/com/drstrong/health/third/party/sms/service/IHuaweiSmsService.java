package com.drstrong.health.third.party.sms.service;

import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;

/**
 * 华为云短信服务
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:47 2024/10/11
 * @Description：华为云短信服务
 * @Modified By：
 */
public interface IHuaweiSmsService {
    void smsCallback(SmsInfoCallBackRequest request);

}
