package com.drstrong.health.order.remote.api.config;

import com.drstrong.health.order.remote.api.order.plus.OrderConfigRemotePlus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author liuqiuyi
 * @date 2023/11/14 18:06
 */
@Configuration
public class FeignRemotePlusAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public OrderConfigRemotePlus orderConfigRemotePlus() {
        return new OrderConfigRemotePlus();
    }
}
