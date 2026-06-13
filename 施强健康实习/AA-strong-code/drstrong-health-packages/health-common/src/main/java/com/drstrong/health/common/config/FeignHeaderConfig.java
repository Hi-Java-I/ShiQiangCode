package com.drstrong.health.common.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

import java.util.Enumeration;
@Configuration
public class FeignHeaderConfig implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();

        if (null != attributes) {
            HttpServletRequest request = attributes.getRequest();
            // 传递此请求的全部请求头
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String nextElement = headerNames.nextElement();
                // 跳过 content-length
                if (nextElement.equals("content-length")){
                    continue;
                }
                requestTemplate.header(nextElement, request.getHeader(nextElement));
            }
        }
    }
}