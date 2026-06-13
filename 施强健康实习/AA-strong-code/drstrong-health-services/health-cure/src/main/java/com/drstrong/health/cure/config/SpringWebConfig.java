package com.drstrong.health.cure.config;

import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author xialiang
 * @Description
 * @date Created in 16:50 2021/9/15
 */
@Configuration
public class SpringWebConfig {
    /**
     * 由于使用eureka+feign，所以请求的时候使用的是IP:PORT请求，所以需要在header中增加X-inner
     *
     * @return
     */
    @ConditionalOnMissingBean
    @Bean
    public RequestInterceptor feignInterceptor() {
        return template -> template.header("X-inner", "1");
    }
}
