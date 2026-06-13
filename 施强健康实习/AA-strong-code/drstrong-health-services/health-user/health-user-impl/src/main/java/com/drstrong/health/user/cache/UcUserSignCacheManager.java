package com.drstrong.health.user.cache;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.wechat.WeChatUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class UcUserSignCacheManager {
    private static final String USER_SIGN_PREFIX = "USER:SIGN:";

    @Value("${user.sign.default.expire.time:3}")
    private long DEFAULT_EXPIRE_TIME;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    public String getUserSignKey(String signPhone) {
        return USER_SIGN_PREFIX + signPhone;
    }

    public Boolean setIfAbsent(String signPhone) {
        return redisTemplate.opsForValue().setIfAbsent(getUserSignKey(signPhone), "1", DEFAULT_EXPIRE_TIME, TimeUnit.SECONDS);
    }
}
