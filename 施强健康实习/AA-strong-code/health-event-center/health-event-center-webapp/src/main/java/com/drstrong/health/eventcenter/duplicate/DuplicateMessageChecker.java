package com.drstrong.health.eventcenter.duplicate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/8/3 12:05
 */

@Component
@Slf4j
public class DuplicateMessageChecker {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value(value = "${duplicate.interval:1}")
    private Integer duplicateInterval;

    @Value(value = "${duplicate.log.switch:false}")
    private Boolean duplicateLogSwitch;

    private static final String REDIS_KEY_PREFIX = "duplicate_consumed_message:";

    public boolean isDuplicate(String messageId) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(REDIS_KEY_PREFIX + messageId, "1", duplicateInterval, TimeUnit.SECONDS);
        if (duplicateLogSwitch) {
            log.info("开始记录防重复缓存，messageId：{}", messageId);
        }
        return !Boolean.TRUE.equals(success);
    }
}