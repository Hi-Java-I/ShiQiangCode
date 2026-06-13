package com.drstrong.health.user.cache;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.wechat.WeChatUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class WeChatCacheManager {
    private static final String USER_WX_PREFIX = "USER:WX:";
    private static final long DEFAULT_EXPIRE_TIME = 3600;

    @Autowired
    private RedisUtils redisUtils;

    /**
     *
     * @param authCode md5(微信授权code)
     * @param wechatUserInfo
     */
    public void setWechatUserInfo(String authCode, WeChatUserInfo wechatUserInfo) {
        redisUtils.set(USER_WX_PREFIX + authCode, JSON.toJSONString(wechatUserInfo), DEFAULT_EXPIRE_TIME);
    }


    /**
     *
     * @param authCode md5(微信授权code)
     */
    public WeChatUserInfo getWechatUserInfo(String authCode) {
        try {
            return JSON.parseObject((String) redisUtils.get(USER_WX_PREFIX + authCode), WeChatUserInfo.class);
        } catch (Exception e) {
            log.error("从缓存中获取微信用户信息失败，authCode:{}", authCode, e);
        }
        return null;
    }
}
