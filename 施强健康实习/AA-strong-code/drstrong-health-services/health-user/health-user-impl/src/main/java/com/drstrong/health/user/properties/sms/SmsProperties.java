package com.drstrong.health.user.properties.sms;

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
}
