package com.naiterui.ehp.bs.cms.modules.security;

import com.naiterui.common.redis.RedisUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/11 15:46
 */
@Component
public class LoginCacheManager {

    @Value("${user.login.expire:600}")
    private Integer userLoginExpire;

    public static final String CMS_LOGIN_TOKEN = "CMS:LOGIN:TOKEN:%s";

    public void setCaptcha(Long userId, Object object) {
        RedisUtil.valueOps().set(generateCacheKey(userId), object, userLoginExpire);
    }

    public void delCaptcha(Long userId) {
        RedisUtil.keyOps().delete(generateCacheKey(userId));
    }

    public Object getCaptcha(Long userId) {
        return RedisUtil.valueOps().getObject(generateCacheKey(userId));
    }

    public String generateCacheKey(Long userId) {
        return String.format(CMS_LOGIN_TOKEN, userId);
    }

}
