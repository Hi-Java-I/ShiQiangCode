package com.drstrong.health.user.cache;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.constants.SmsCacheConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 短信缓存
 */
@Component
public class SmsCodeCacheManager {
    @Autowired
    private RedisUtils redisUtils;

    public String getSmsCode(String mobile, String cacheKey) {
        return CharSequenceUtil.isEmpty(mobile) ? CharSequenceUtil.EMPTY : Optional
                .ofNullable(redisUtils.get(SmsCacheConstants.getCacheKey(cacheKey, mobile)))
                .map(String::valueOf).orElse(CharSequenceUtil.EMPTY);
    }
}
