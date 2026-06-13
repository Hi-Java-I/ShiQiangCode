package com.drstrong.ai.assistant.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

/**
 * feign拦截器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:11 2025/7/9
 * @description ：feign拦截器
 */
//@Configuration
public class FeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("env", "3");
    }
}
