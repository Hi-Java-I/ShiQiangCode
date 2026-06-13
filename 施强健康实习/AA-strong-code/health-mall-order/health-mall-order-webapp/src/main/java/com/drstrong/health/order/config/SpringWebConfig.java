package com.drstrong.health.order.config;

import feign.RequestInterceptor;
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
    @Bean
    public RequestInterceptor feignInterceptor() {
        RequestInterceptor requestInterceptor = template -> template.header("X-inner", "1");
        return requestInterceptor;
    }
}
