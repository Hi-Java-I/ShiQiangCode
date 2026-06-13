package com.drstrong.health.user.cache;

import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/23 23:11
 */
@Component
@Slf4j
public class ContractSyncJobCacheManager {
    @Resource
    private RedisUtils redisUtils;

    public static final String LOCK_PREFIX = "USER:LOCK:CONTRACT:SYNC:JOB";
    public static final Integer DEFAULT_EXPIRE = 3600;

    public void lock() {
        redisUtils.set(LOCK_PREFIX, DEFAULT_EXPIRE, DEFAULT_EXPIRE);
    }

    public boolean isUnLocked() {
        return null == redisUtils.get(LOCK_PREFIX);
    }

    public void unLock() {
        redisUtils.del(LOCK_PREFIX);
    }
}
