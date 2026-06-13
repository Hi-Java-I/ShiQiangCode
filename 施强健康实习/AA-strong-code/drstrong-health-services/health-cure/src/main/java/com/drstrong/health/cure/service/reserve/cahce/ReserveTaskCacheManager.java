package com.drstrong.health.cure.service.reserve.cahce;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/8 9:36
 */
@Component
@Slf4j
public class ReserveTaskCacheManager {
    private static final String REMIND_RESERVE_PREFIX = "CURE:REMIND:RESERVE:%s";

    @Value("${cure.reserve.task.remind.expire:86400}")
    private Integer expireTime = 86400;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void setCache() {
        String key = generateCacheKey();
        redisTemplate.opsForValue().set(key, 1, expireTime);
    }

    public boolean existCache() {
        String key = generateCacheKey();
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void delCache() {
        String key = generateCacheKey();
        redisTemplate.delete(key);
    }

    private String generateCacheKey() {
        return String.format(REMIND_RESERVE_PREFIX, DateUtil.format(DateUtil.date(), "yyyy-MM-dd"));
    }
}
