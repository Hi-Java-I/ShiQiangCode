package com.naiterui.ehp.bs.emr.config;

import com.naiterui.ehp.bp.support.security.InterceptorAddition;
import com.naiterui.ehp.bs.emr.interceptor.LoginInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author guoyongxiang
 */
@Configuration
public class InterceptorConfig {

//    @Autowired
//    private IRemoter remoter;

    @Bean
    public InterceptorAddition loginInterceptor() {
        return InterceptorAddition.build(new LoginInterceptor()).addPathPatterns("/**");
    }

}