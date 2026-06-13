package com.drstrong.health.uaa.service.wechat.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.wechat.config.WeChatConfig;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;
import com.drstrong.health.uaa.wechat.properties.WeChatAppProperties;
import com.drstrong.health.uaa.wechat.properties.WeChatMiniAppProperties;
import com.drstrong.health.uaa.service.wechat.IWeChatApiService;
import com.drstrong.health.uaa.wechat.result.Code2Session;
import com.drstrong.health.uaa.wechat.result.WeChatAccessToken;
import com.drstrong.health.uaa.wechat.result.WeChatUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WeChatApiServiceImpl implements IWeChatApiService {
    @Autowired
    private WeChatConfig weChatConfig;
    private static final String GRANT_TYPE_AUTHORIZATION_CODE = "authorization_code";
    private static final String WECHAT_APP_AUTHORIZE_CODE_ACCESSTOKEN = "https://api.weixin.qq.com/sns/jscode2session?";
    private static final String WECHAT_URL_FOR_USER = "https://api.weixin.qq.com/sns/userinfo?";

    @Override
    public Result<Code2Session> getWeChatAppletAuthorizeAccessToken(String code) {
        Map<String, Object> paramMap = new HashMap<>();
        Code2Session tokenResult = new Code2Session();

        WeChatMiniAppProperties properties = weChatConfig.weChatMiniAppProperties();

        paramMap.put("appid", properties.getAppId());
        paramMap.put("secret", properties.getAppSecret());
        paramMap.put("js_code", code);
        paramMap.put("grant_type", GRANT_TYPE_AUTHORIZATION_CODE);
        try {
            tokenResult = JSON.parseObject(HttpUtil.get(WECHAT_APP_AUTHORIZE_CODE_ACCESSTOKEN, paramMap), Code2Session.class);
        } catch (Exception e) {
            log.error("获取微信accessToken异常, code:{}", code, e);
        }
        return Result.success(tokenResult);
    }

    @Override
    public Result<WeChatAccessToken> getAppAuthorizeAccessToken(String code) {
        Map<String, Object> paramMap = new HashMap<>();
        WeChatAccessToken tokenResult;

        WeChatAppProperties properties = weChatConfig.weChatAppProperties();

        paramMap.put("appid", properties.getAppId());
        paramMap.put("secret", properties.getAppSecret());
        paramMap.put("code", code);
        paramMap.put("grant_type", GRANT_TYPE_AUTHORIZATION_CODE);
        try {
            tokenResult = JSON.parseObject(HttpUtil.get(WECHAT_APP_AUTHORIZE_CODE_ACCESSTOKEN, paramMap), WeChatAccessToken.class);

            if (null == tokenResult || CharSequenceUtil.isEmpty(tokenResult.getAccessToken())) {
                log.error("获取token失败, code:{}", code);
                return Result.failed(LoginResultEnum.FAIL_GET_WECHAT_INFO);
            }
            return Result.success(tokenResult);
        } catch (Exception e) {
            log.error("获取微信accessToken异常, code:{}", code, e);
            return Result.failed(LoginResultEnum.FAIL_GET_WECHAT_INFO);
        }
    }

    public Result<WeChatUserInfo> getAppUserInfo(String accessToken, String openId) {
        WeChatUserInfo userInfo = new WeChatUserInfo();
        if (StringUtils.isBlank(accessToken)) {
            return Result.failed(userInfo, "accessToken参数为空");
        }
        try {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("access_token", accessToken);
            paramMap.put("openid", openId);
            paramMap.put("lang", "zh_CN");
            String response = HttpUtil.get(WECHAT_URL_FOR_USER, paramMap);
            log.info("获取用户信息信息结果:{}", response);
            userInfo = JSON.parseObject(response, WeChatUserInfo.class);
            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("获取微信用户信息失败，accessToken：{}，openId：{}", accessToken, openId, e);
            return Result.failed(LoginResultEnum.FAIL_GET_WECHAT_INFO);
        }
    }
}
