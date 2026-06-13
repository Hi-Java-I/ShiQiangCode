package com.drstrong.health.message.service.weChat.Impl;

import com.drstrong.health.message.config.WeChatConfig;
import com.drstrong.health.message.config.WeChatProperties;
import com.drstrong.health.message.fegin.IPatientFeignClient;
import com.drstrong.health.message.remote.PatientFeignClientPlus;
import com.drstrong.health.message.service.weChat.IAccessTokenService;
import com.drstrong.health.message.service.weChat.WeChatAccessTokenCacheManager;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Service
@Slf4j
public class AccessTokenServiceImpl implements IAccessTokenService {

    private static final String ACCESSTOKEN_KEY_PRE = "naiterui-wechat|ACCESSTOKEN_";

    @Autowired
    WeChatConfig weChatConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Resource
    private PatientFeignClientPlus patientFeignClientPlus;

    @Resource
    private WeChatAccessTokenCacheManager weChatAccessTokenCacheManager;

    @Override
    public String accessToken() {
        WeChatProperties configProperties = weChatConfig.appProperties();
        String appId = configProperties.getAppId();
        String accessToken = Optional.ofNullable(appId)
                .map(s -> this.accessTokenKey(appId))
                .map(cacheKey -> (String)redisUtils.get(cacheKey))
                .orElse(null);
        if (null == accessToken) {
            // TODO 远程调用patient服务刷新token  , 后期优化
            accessToken = patientFeignClient.appRefreshAccessToken(appId, configProperties.getAppSecret());
            log.info("远程调用获取 accessToken:{}",accessToken);
        }
        return accessToken;
    }

    @Override
    public String refreshAccessToken() {
        WeChatProperties configProperties = weChatConfig.appProperties();
        String accessToken = patientFeignClient.appRefreshAccessToken(configProperties.getAppId(), configProperties.getAppSecret());
        log.info("远程调用获取 accessToken:{}", accessToken);
        return accessToken;
    }

    @Override
    public String getToken() {
        WeChatProperties configProperties = weChatConfig.appProperties();
        return weChatAccessTokenCacheManager.getToken(configProperties.getAppId(), configProperties.getAppSecret());
    }

    private String accessTokenKey(String appId) {
        return ACCESSTOKEN_KEY_PRE + appId;
    }
}
