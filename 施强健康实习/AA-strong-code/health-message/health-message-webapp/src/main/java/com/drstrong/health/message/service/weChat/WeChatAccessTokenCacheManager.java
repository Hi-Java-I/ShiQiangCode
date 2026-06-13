package com.drstrong.health.message.service.weChat;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/2 16:44
 */
@Component
@Slf4j
public class WeChatAccessTokenCacheManager {

    private static final String STABLE_TOKEN_PREFIX = "MESSAGE:WECHAT:TOKEN:PREFIX:%s";

    @Value("${wechat.stable.token.url:https://api.weixin.qq.com/cgi-bin/stable_token}")
    private String wechatTokenUrl;

    @Value("${wechat.stable.token.expire:3600}")
    private Integer wechatTokenExpire;

    @Autowired
    private RedisUtils redisUtils;

    public String getToken(String appId, String appSecret) {
        String token = (String) redisUtils.get(String.format(STABLE_TOKEN_PREFIX, appId));
        return CharSequenceUtil.isNotEmpty(token) ? token : refreshToken(appId, appSecret);
    }


    public String refreshToken(String appId, String appSecret) {
        AccessTokenResponse tokenFromWeChat = getTokenFromWeChat(appId, appSecret);
        redisUtils.set(String.format(STABLE_TOKEN_PREFIX, appId), tokenFromWeChat.getAccess_token(), wechatTokenExpire);
        return tokenFromWeChat.getAccess_token();
    }

    public AccessTokenResponse getTokenFromWeChat(String appId, String appSecret) {
        String result;
        HashMap<String, Object> accessTokenRequestMap = new HashMap<>();
        try {
            accessTokenRequestMap.put("appid", appId);
            accessTokenRequestMap.put("secret", appSecret);
            accessTokenRequestMap.put("grant_type", "client_credential");
            accessTokenRequestMap.put("force_refresh", true);
            log.info("[wechat_stable_token]获取AccessToken, url:{}, param:{}", wechatTokenUrl, accessTokenRequestMap);
            result = HttpUtil.post(wechatTokenUrl, JSON.toJSONString(accessTokenRequestMap));
            log.info("[wechat_stable_token]获取AccessToken, result:{}", result);
            return JSON.parseObject(result, AccessTokenResponse.class);
        } catch (Exception e) {
            log.error("[wechat_stable_token]获取AccessToken失败", e);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }
}
