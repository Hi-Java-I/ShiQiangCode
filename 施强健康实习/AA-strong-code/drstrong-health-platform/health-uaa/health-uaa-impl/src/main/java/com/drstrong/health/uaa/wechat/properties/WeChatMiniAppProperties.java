package com.drstrong.health.uaa.wechat.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

@Data
public class WeChatMiniAppProperties {
    /**
     * 账号id
     */
    @Value("${wechat.miniapp.appId}")
    private String appId;
    /**
     * 账号秘钥
     */
    @Value("${wechat.miniapp.appSecret}")
    private String appSecret;
}
