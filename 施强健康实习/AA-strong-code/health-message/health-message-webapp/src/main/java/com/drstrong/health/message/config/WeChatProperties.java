package com.drstrong.health.message.config;

import lombok.Data;

/**
 * 微信配置信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Data
public class WeChatProperties {
    /**
     * 账号id
     */
    private String appId;
    /**
     * 账号秘钥
     */
    private String appSecret;
    /**
     * token
     */
    private String token;
    /**
     * 秘钥
     */
    private String aseKey;

    /**
     * AccessToken
     */
    private String accessToken;
}
