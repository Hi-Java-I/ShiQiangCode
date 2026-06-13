package com.drstrong.health.message.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@RefreshScope
@Component
@Data
public class SmsProperties {
    @Value("${sms.url}")
    private String url;

    @Value("${sms.appId}")
    private String appId;

    @Value("${sms.baseCode}")
    private String baseCode;

    @Value("${sms.length}")
    private Integer length;

    @Value("${sms.loginTemplate}")
    private String loginTemplate;

    @Value("${sms.validateTime}")
    private Integer validateTime;

    @Value("${sms.sendInterval}")
    private Integer sendInterval;

    @Value("${sms.sendMaxCount}")
    private Integer sendMaxCount;

    @Value("${sms.wechat-program.index-url:https://wx.drstrong.cn/test4}")
    private String wechatProgramIndexUrl;

    @Value("${sms.doctor-app.index-url:https://ad.drstrong.cn/huihui/doctor}")
    private String doctorAppIndexUrl;

    @Value("${sms.wechat-program.param-base-url:/test4?p=}")
    private String wechatProgramParamBaseUrl;

    @Value("${sms.wechat-program.param-base-url:/link.html?}")
    private String wechatProgramLinkBaseUrl;

    @Value("${sms.doctor-app.param-base:?s=%s&key=%s}")
    private String doctorAppParamBaseUrl;
}
