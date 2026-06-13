package com.drstrong.health.user.cache;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.user.dto.request.source.payload.SelfLoginPayloadRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class SourceCacheManager {
    private static final String USER_SCENE_PREFIX = "USER_SCENE:";

    @Value("${user.sign.default.expire.time:1}")
    private long DEFAULT_EXPIRE_TIME;

    @Value("${source.cache.enable:true}")
    private boolean sourceCacheEnable;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    public String getUserSceneKey(Integer userType, Integer userScene) {
        return USER_SCENE_PREFIX + userType + StrUtil.COLON + userScene;
    }

    public boolean enable() {
        return sourceCacheEnable;
    }

    public void set(Integer userType, Integer userScene, SourceConfigEntity sourceConfigEntity) {
        redisTemplate.opsForValue().set(getUserSceneKey(userType, userScene), JSON.toJSONString(sourceConfigEntity), DEFAULT_EXPIRE_TIME, TimeUnit.DAYS);
    }

    public SourceConfigEntity get(Integer userType, Integer userScene) {
        try {
            return JSON.parseObject((String) redisTemplate.opsForValue().get(getUserSceneKey(userType, userScene)), SourceConfigEntity.class);
        } catch (Exception e) {
            log.error("REDIS 获取用户场景失败", e);
            return null;
        }
    }
}
