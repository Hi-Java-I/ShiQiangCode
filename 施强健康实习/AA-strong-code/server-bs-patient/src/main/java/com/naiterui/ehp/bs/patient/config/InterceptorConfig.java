package com.naiterui.ehp.bs.patient.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.naiterui.ehp.bp.support.security.InterceptorAddition;
import com.naiterui.ehp.bs.patient.interceptor.LoginInterceptor;
import com.naiterui.ehp.bs.patient.interceptor.VersionInterceptor;

/**
 * @author guoyongxiang
 */
@Configuration
public class InterceptorConfig {


    @Bean
    public InterceptorAddition loginInterceptor() {
        return InterceptorAddition.build(new LoginInterceptor()).addPathPatterns("/**");
    }

    @Bean
    public InterceptorAddition versionInterceptor() {
        return InterceptorAddition.build(new VersionInterceptor()).addPathPatterns("/**");
    }

}