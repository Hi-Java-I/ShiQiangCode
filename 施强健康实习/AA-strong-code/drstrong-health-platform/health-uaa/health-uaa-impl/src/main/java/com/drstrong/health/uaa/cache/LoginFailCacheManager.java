package com.drstrong.health.uaa.cache;

import com.drstrong.health.uaa.utils.RedisUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class LoginFailCacheManager {
    @Resource
    private RedisUtils redisUtils;

    public Long incr(Long ucUserId) {
        long incr = redisUtils.incr(generateCacheKey(ucUserId), 1);
        redisUtils.expire(generateCacheKey(ucUserId), 1800);
        return incr;
    }

    public void del(Long ucUserId) {
        redisUtils.del(generateCacheKey(ucUserId));
    }

    public String generateCacheKey(Long ucUserId) {
        return String.format("%s%s", CacheConstants.CH_LOGIN_FAIL_PREFIX, ucUserId);
    }
}
