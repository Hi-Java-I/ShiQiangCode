package com.drstrong.health.assistant.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: zsy
 * @Date: 2024/8/30 21:29
 */
@Configuration
public class DataStatisticsFeignInterceptor implements RequestInterceptor {
    @Value("${bigData.dbapi.appId:p0p0rGnwFCHkSP6R}")
    private String appId;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("AppId", appId);
        requestTemplate.header("content-type", "application/json");
    }
}
