package com.drstrong.health.user.service.redis;

public interface IRedisService {

    long incr(String key);
}
