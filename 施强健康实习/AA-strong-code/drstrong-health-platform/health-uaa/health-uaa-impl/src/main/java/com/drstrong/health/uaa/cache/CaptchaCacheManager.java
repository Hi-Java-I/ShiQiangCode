package com.drstrong.health.uaa.cache;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.uaa.utils.RedisUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 验证码缓存管理器 - （目前使用端：合作医院）
 */
@Component
public class CaptchaCacheManager {

    @Resource
    private RedisUtils redisUtils;

    public void setCaptcha(String uuid, String code) {
        redisUtils.set(generateCacheKey(uuid), code, 300);
    }

    public void delCaptcha(String uuid) {
        redisUtils.del(generateCacheKey(uuid));
    }

    public String getCaptcha(String uuid) {
        return String.valueOf(redisUtils.get(generateCacheKey(uuid)));
    }

    public String generateCacheKey(String uuid) {
        return String.format("%s%s", CacheConstants.CH_CAPTCHA_PREFIX, uuid);
    }

    // 验证码默认只校验一次
    public boolean verify(String uuid, String captcha) {
        boolean result = CharSequenceUtil.isNotEmpty(captcha) && captcha.equals(getCaptcha(uuid));
        delCaptcha(uuid);
        return result;
    }
}
