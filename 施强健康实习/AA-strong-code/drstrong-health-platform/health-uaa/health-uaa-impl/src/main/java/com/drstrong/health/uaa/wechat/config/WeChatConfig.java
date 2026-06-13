package com.drstrong.health.uaa.wechat.config;

import com.drstrong.health.uaa.wechat.properties.WeChatAppProperties;
import com.drstrong.health.uaa.wechat.properties.WeChatMiniAppProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WeChatConfig {
    /**
     * App配置属性
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.app")
    public WeChatAppProperties weChatAppProperties() {
        return new WeChatAppProperties();
    }

    /**
     * 小程序
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.miniapp")
    public WeChatMiniAppProperties weChatMiniAppProperties() {
        return new WeChatMiniAppProperties();
    }
}
