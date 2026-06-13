package com.naiterui.ehp.bs.doctor.config;

import com.naiterui.ehp.bs.doctor.interceptor.FeignInterceptor;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;



public class FeignInterceptorConfig {

    @Bean("myInterceptor")
    public RequestInterceptor getRequestInterceptor() {
        return new FeignInterceptor();
    }
}
