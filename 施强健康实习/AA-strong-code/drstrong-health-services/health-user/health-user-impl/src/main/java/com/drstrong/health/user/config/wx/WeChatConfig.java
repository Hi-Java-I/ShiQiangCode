package com.drstrong.health.user.config.wx;

import com.drstrong.health.user.properties.wx.WeChatAppProperties;
import com.drstrong.health.user.properties.wx.WeChatMiniAppProperties;
import com.drstrong.health.user.properties.wx.WeChatProperties;
import com.drstrong.health.user.properties.wx.WeChatPropertiesTwo;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 微信配置信息
 *
 * @author zhoupeipei
 * @date 2019-06-12 20:18
 * @since 1.0.0
 */
@Configuration
public class WeChatConfig {
    /**
     * 公众号配置属性
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.pa")
    public WeChatProperties paProperties() {
        return new WeChatProperties();
    }

    /**
     * 公众号2配置属性
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.pa2")
    public WeChatPropertiesTwo pa2Properties() {
        return new WeChatPropertiesTwo();
    }

    /**
     * App配置
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.app")
    public WeChatAppProperties appProperties() {
        return new WeChatAppProperties();
    }

    /**
     * 微信小程序配置
     * @return
     */
    @Bean
    @ConfigurationProperties(prefix = "wechat.miniapp")
    public WeChatMiniAppProperties miniappProperties() {
        return new WeChatMiniAppProperties();
    }

}
