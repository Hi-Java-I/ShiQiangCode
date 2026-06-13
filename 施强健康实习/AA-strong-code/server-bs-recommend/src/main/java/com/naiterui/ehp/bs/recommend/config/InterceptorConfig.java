package com.naiterui.ehp.bs.recommend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.naiterui.ehp.bp.support.security.InterceptorAddition;
import com.naiterui.ehp.bs.recommend.interceptor.LoginInterceptor;

/**
 * @author guoyongxiang
 */
@Configuration
public class InterceptorConfig {

    @Bean
    public InterceptorAddition loginInterceptor() {
        return InterceptorAddition.build(new LoginInterceptor()).addPathPatterns("/**");
    }

}