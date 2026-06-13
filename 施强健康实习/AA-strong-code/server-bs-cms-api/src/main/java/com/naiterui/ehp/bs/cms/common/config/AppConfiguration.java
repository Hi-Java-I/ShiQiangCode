package com.naiterui.ehp.bs.cms.common.config;

import feign.Logger;
import feign.Request;
import feign.RequestInterceptor;
import feign.Retryer;
import java.net.URLEncoder;

import org.apache.commons.codec.Charsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class AppConfiguration {

    @Bean
    @Profile({ "dev", "test2" })
    public Logger.Level feignLoggerLevel() {
        return feign.Logger.Level.FULL;
    }

    /**
     * 重试
     */
    @Bean
    public Retryer feignRetry() {
        return new Retryer.Default();
    }

    /**
     * 设置请求的连接和处理的超时时间
     */
    @Bean
    public Request.Options feignRequestOptions() {
//        return new Request.Options(5000, 5000);
        return new Request.Options(10000, 60000);
    }

    @Bean
    public RequestInterceptor feignInterceptor() {
        return template -> {
            template.header("X-inner", "1");
            try {
                String operator = URLEncoder.encode(UserUtils.getUser().getName(), Charsets.UTF_8.name());
                template.header("operator", operator);
                log.debug("增加header，当前操作人 {}", operator);
            } catch (Exception ignored) {
                template.header("operator", "CMS");
            }
        };
    }

}
