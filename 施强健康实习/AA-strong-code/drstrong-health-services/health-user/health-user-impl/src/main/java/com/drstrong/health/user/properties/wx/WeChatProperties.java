package com.drstrong.health.user.properties.wx;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

/**
 * 微信配置信息-海南公众号
 */
@Data
public class WeChatProperties {
    /**
     * 账号id
     */
    @Value("${wechat.pa.appId}")
    private String appId;
    /**
     * 账号秘钥
     */
    @Value("${wechat.pa.appSecret}")
    private String appSecret;
    /**
     * token
     */
    @Value("${wechat.pa.token}")
    private String token;
    /**
     * 秘钥
     */
    @Value("${wechat.pa.aseKey}")
    private String aseKey;

    /**
     * AccessToken
     */
    private String accessToken;

}
