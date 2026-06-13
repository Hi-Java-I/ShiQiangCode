package com.drstrong.health.im.service.impl;

import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.enums.RateLimiterEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author liping
 * @since 2022/9/5
 */
@Service
public class RateLimiterHandler {

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Qualifier("getRedisScript")
    @Resource
    RedisScript<Long> rateLimitLua;

    @Qualifier("getInitRedisScript")
    @Resource
    RedisScript<Long> rateLimitInitLua;

    public RateLimiterEnum initToken(String key){
        RateLimiterEnum token;
        Long currMillSecond = stringRedisTemplate.execute(RedisServerCommands::time);
        Long acquire = stringRedisTemplate.execute(rateLimitInitLua,
                Collections.singletonList(getKey(key)), currMillSecond.toString(), "10", "20", "20", "drstrong");
        if (acquire == 1) {
            token = RateLimiterEnum.SUCCESS;
        } else if (acquire == 0) {
            token = RateLimiterEnum.SUCCESS;
        } else {
            token = RateLimiterEnum.FAILED;
        }
        return token;
    }

    /**
     * 获得key操作
     *
     * @param key
     * @return
     */
    public RateLimiterEnum acquire(String key) {
        return acquire(key, 1);
    }

    public RateLimiterEnum acquire(String key, Integer permits) {
        RateLimiterEnum token;
        Long currMillSecond = stringRedisTemplate.execute(RedisServerCommands::time);
        Long accquire = stringRedisTemplate.execute(rateLimitLua, Collections.singletonList(getKey(key)), permits.toString(), currMillSecond.toString());
        if (accquire == 1) {
            token = RateLimiterEnum.SUCCESS;
        } else {
            token = RateLimiterEnum.FAILED;
        }
        return token;
    }

    public String getKey(String key) {
        return CommonConstant.RATE_LIMIT_KEY + key;
    }

}
