package com.naiterui.ehp.bs.patient.vo.responseparam;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccessTokenParam {

    // 调用凭证
    private String accessToken;
    // 调用凭证超时时间，单位（秒）
    private Integer expiresIn;
    // 刷新access_token
    private String refreshToken;
    // 用户唯一标识
    private String openid;
    // 授权作用域
    private String scope;

    public String getAccessToken() {
        return this.accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Integer getExpiresIn() {
        return this.expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getRefreshToken() {
        return this.refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getOpenid() {
        return this.openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getScope() {
        return this.scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public boolean selfValidate() {
        return !(StringUtils.isBlank(this.accessToken) || StringUtils.isBlank(this.openid));
    }

}
