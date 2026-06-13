/*
package com.drstrong.health.im.util;

import com.drstrong.health.common.exception.BusinessException;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RateLimiterUtils {

    @Autowired
    private RedissonClient redisson;

    private static final Map<String, RRateLimiter> limiterMap = new HashMap<>();

    */
/**
     * 该方法阻塞
     *
     * @param key
     *//*

    public void acquire(String key) {
        RRateLimiter limiter = initAndGetRateLimiter(key);
        limiter.acquire();
    }

    private RRateLimiter initAndGetRateLimiter(String key) {
        if (limiterMap.get(key) == null) {
            synchronized (this) {
                if (limiterMap.get(key) == null) {
                    RRateLimiter rateLimiter = redisson.getRateLimiter(key);
                    // 设置速率，1秒中产生30个令牌
                    rateLimiter.trySetRate(RateType.OVERALL, 30, 1, RateIntervalUnit.SECONDS);
                    limiterMap.put(key, rateLimiter);
                }
            }
        }
        RRateLimiter limiter = limiterMap.get(key);
        if (limiter == null) {
            throw new BusinessException("获取限流器失败");
        }
        return limiter;
    }
}
*/
