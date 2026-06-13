package com.naiterui.ehp.bs.doctor.config;

import com.naiterui.ehp.bs.doctor.interceptor.RequestHeaderInterceptor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// TODO liuyi 这里的配置不能添加，会导致访问远程接口异常
//@Configuration
public class FilterConfig {
//    @Bean
    public FilterRegistrationBean<RequestHeaderInterceptor> loggingFilter() {
        FilterRegistrationBean<RequestHeaderInterceptor> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestHeaderInterceptor());
        registrationBean.addUrlPatterns("/*"); // 拦截所有请求
        return registrationBean;
    }
}
