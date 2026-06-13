package com.drstrong.health.uaa.wechat.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

@Data
public class WeChatAppProperties {
    /**
     * 账号id
     */
    @Value("${wechat.app.appId}")
    private String appId;
    /**
     * 账号秘钥
     */
    @Value("${wechat.app.appSecret}")
    private String appSecret;
}
