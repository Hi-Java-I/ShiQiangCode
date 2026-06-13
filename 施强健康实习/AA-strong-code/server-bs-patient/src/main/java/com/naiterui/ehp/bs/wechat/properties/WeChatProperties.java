package com.naiterui.ehp.bs.wechat.properties;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 微信配置信息
 * @author zhoupeipei
 * @date 2019-06-12 20:13
 * @since 1.0.0
 */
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

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAseKey() {
        return aseKey;
    }

    public void setAseKey(String aseKey) {
        this.aseKey = aseKey;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
