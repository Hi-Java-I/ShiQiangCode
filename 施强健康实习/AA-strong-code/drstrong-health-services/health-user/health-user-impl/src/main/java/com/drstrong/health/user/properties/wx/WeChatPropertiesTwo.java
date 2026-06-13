package com.drstrong.health.user.properties.wx;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

/**
 * 微信配置信息-桐庐公众号
 */
@Data
public class WeChatPropertiesTwo {
    /**
     * 账号id
     */
    @Value("${wechat.pa2.appId}")
    private String appId;
    /**
     * 账号秘钥
     */
    @Value("${wechat.pa2.appSecret}")
    private String appSecret;
    /**
     * token
     */
    @Value("${wechat.pa2.token}")
    private String token;
    /**
     * 秘钥
     */
    @Value("${wechat.pa2.aseKey}")
    private String aseKey;

    /**
     * AccessToken
     */
    private String accessToken;

}
