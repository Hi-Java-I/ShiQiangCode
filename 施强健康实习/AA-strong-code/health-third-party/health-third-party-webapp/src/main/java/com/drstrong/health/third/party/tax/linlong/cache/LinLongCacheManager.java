package com.drstrong.health.third.party.tax.linlong.cache;

import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:45
 */
@Component
@Slf4j
public class LinLongCacheManager {
    private static final String TOKEN_PREFIX = "LINGLONG:TOKEN";
    @Value("${lin-long.token-expired:6600}")
    private long tokenExpired;

    @Resource
    private RedisUtils redisUtils;

    public void setToken(String token) {
        redisUtils.set(TOKEN_PREFIX, token, tokenExpired);
    }

    public String getToken() {
        return (String) redisUtils.get(TOKEN_PREFIX);
    }
}
