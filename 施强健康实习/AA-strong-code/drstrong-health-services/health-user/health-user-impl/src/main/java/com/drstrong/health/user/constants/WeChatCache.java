package com.drstrong.health.user.constants;

import java.util.concurrent.TimeUnit;

public class WeChatCache {
    private static final String ACCESSTOKEN_KEY_PRE = "naiterui-wechat|ACCESSTOKEN_";

    private static final String ACCESSTOKEN_LOCK_PRE = "naiterui-wechat|ACCESSTOKEN_LOCK";

    private static final String REFRESH_ACCESSTOKEN_LOCK_PRE = "naiterui-wechat|REFRESH_ACCESSTOKEN_LOCK";

    /**
     * accesstoken  缓存有效期   1小时57分钟
     */
    public static final int ACCESS_TOKEN_CACHE_TIME = (int) TimeUnit.MINUTES.toSeconds(117L);

    /**
     * accesstoken 缓存key
     */
    public static String accessTokenKey(String appId) {
        return ACCESSTOKEN_KEY_PRE + appId;
    }

    /**
     * accesstoken 刷新锁缓存key
     */
    public static String accessTokenLockKey(String appId) {
        return ACCESSTOKEN_LOCK_PRE + appId;
    }

    public static String refreshAccessTokenLockKey(String appId) {
        return REFRESH_ACCESSTOKEN_LOCK_PRE + appId;
    }
}
