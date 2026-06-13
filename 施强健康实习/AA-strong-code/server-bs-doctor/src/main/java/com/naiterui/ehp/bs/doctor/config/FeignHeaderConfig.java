package com.naiterui.ehp.bs.doctor.config;

import com.naiterui.ehp.bs.doctor.holder.RequestContextHolder;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class FeignHeaderConfig implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {

        // 从上下文中获取请求头信息
        Map<String, String> headers = RequestContextHolder.getHeaders();

        // 将上下文中的请求头信息添加到 Feign 请求中
        if (headers != null) {
            headers.forEach(requestTemplate::header);
        }

    }
}