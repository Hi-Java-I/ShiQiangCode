package com.drstrong.health.uaa.cache;

public class CacheConstants {
    private CacheConstants() {

    }

    // 合作医院验证码缓存key
    public static final String CH_CAPTCHA_PREFIX = "UAA:CH:CAPTCHA:";

    // 合作医院登陆失败次数患者key
    public static final String CH_LOGIN_FAIL_PREFIX = "UAA:CH:LOGIN:FAIL:";
}
