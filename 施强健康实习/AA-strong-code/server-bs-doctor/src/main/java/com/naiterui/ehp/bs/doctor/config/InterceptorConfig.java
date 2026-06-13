package com.naiterui.ehp.bs.doctor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.naiterui.ehp.bp.support.security.InterceptorAddition;
import com.naiterui.ehp.bs.doctor.interceptor.LoginInterceptor;
import com.naiterui.ehp.bs.doctor.interceptor.PasswordExpireInterceptor;
import com.naiterui.ehp.bs.doctor.interceptor.VersionInterceptor;

/**
 * @author guoyongxiang
 */
@Configuration
public class InterceptorConfig {

    @Bean
    public InterceptorAddition versionInterceptor() {
        return InterceptorAddition.build(new VersionInterceptor()).addPathPatterns("/**");
    }

    @Bean
    public InterceptorAddition loginInterceptor() {
        return InterceptorAddition.build(new LoginInterceptor()).addPathPatterns("/**");
    }

    /*@Bean
    public InterceptorAddition passwordExpireInterceptor() {
        return InterceptorAddition.build(new PasswordExpireInterceptor()).addPathPatterns("/**");
    }*/

}