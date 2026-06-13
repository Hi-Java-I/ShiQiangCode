package com.drstrong.health.user.service.redis.impl;

import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.service.redis.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
@Service
public class RedisServiceImpl implements IRedisService {

    private final RedisUtils redisUtils;

    @Autowired
    public RedisServiceImpl(RedisUtils redisUtils) {
        this.redisUtils = redisUtils;
    }

    @Override
    public long incr(String key) {
        return redisUtils.incr(key, 1L);
    }
}
