package com.drstrong.health.message.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 微信配置信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Configuration
public class WeChatConfig {
    /**
     * 小程序配置属性
     *
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.miniprogram")
    public WeChatProperties appProperties() {
        return new WeChatProperties();
    }

    /**
     * 海南配置属性
     *
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.pa")
    public WeChatProperties haiNanProperties() {
        return new WeChatProperties();
    }

    /**
     * 海南配置属性
     *
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.pa2")
    public WeChatProperties tongLuProperties() {
        return new WeChatProperties();
    }

}
