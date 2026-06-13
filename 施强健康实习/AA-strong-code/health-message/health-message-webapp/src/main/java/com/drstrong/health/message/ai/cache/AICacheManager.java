package com.drstrong.health.message.ai.cache;

import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.ai.constant.AIConstants;
import com.drstrong.health.message.ai.properties.AIProperties;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 16:38
 */
@Component
public class AICacheManager {

    @Autowired
    private RedisUtils redisUtils;

    @Resource
    private AIProperties aiProperties;


    public String generateLimitKey(Long ucUserId, Integer accountType) {
        String emUserId = UserUtil.getEmUserId(ucUserId, accountType);
        return String.format(AIConstants.AI_USE_REDIS_KEY, emUserId);
    }

    public boolean setIfAbsentAiLimit(Long ucUserId, Integer accountType) {
        String key = generateLimitKey(ucUserId, accountType);
        return redisUtils.setIfAbsent(key, AIConstants.AI_USE_REDIS_VALUE, aiProperties.getExpireTime().longValue() - aiProperties.getExpireDiffTime());
    }

    public long ddlAiLimit(Long ucUserId, Integer accountType) {
        String key = generateLimitKey(ucUserId, accountType);
        return redisUtils.getExpire(key);
    }
}
