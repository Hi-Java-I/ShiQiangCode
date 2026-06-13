package com.naiterui.ehp.bs.wechat.service.impl;

import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.wechat.properties.WeChatPropertiesTwo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.wechat.config.WeChatConfig;
import com.naiterui.ehp.bs.wechat.properties.WeChatProperties;
import com.naiterui.ehp.bs.wechat.protocol.result.AuthAccessToken;
import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;
import com.naiterui.ehp.bs.wechat.service.IWebAuthorizeApiService;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;

/**
 * @author zhoupeipei
 * @date 2019-06-24 16:41
 * @since 1.0.0
 */
@Service
public class WebAuthorizeApiServiceImpl implements IWebAuthorizeApiService {
    @Autowired
    WeChatConfig weChatConfig;

    @Override
    public String getWebAuthorizeUrlSilent(Integer agencyId, String redirectUrl, String params) {
        String appId = getAppIdByAgencyId(agencyId);
        redirectUrl = redirectUrl + "?agencyId=" + agencyId;
        return WeChatApiUtil.getWebAuthorize(appId, redirectUrl, true, params);
    }

    private String getAppIdByAgencyId(Integer agencyId) {
        String appId;
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            WeChatPropertiesTwo propertiesTwo = weChatConfig.pa2Properties();
            appId = propertiesTwo.getAppId();
        } else {
            WeChatProperties properties = weChatConfig.paProperties();
            appId = properties.getAppId();
        }
        return appId;
    }

    @Override
    public String getWebAuthorizeUrlSilent(Integer agencyId, String redirectUrl, String params, String hrefText) {
        String url = this.getWebAuthorizeUrlSilent(agencyId, redirectUrl, params);
        return "<a href=\"" + url + "\">" + hrefText + "</a>";
    }

    @Override
    public String getWebAuthorizeUrl(Integer agencyId, String redirectUrl, String params) {
        String appId = getAppIdByAgencyId(agencyId);
        return WeChatApiUtil.getWebAuthorize(appId, redirectUrl, false, params);
    }

    @Override
    public String codeForOpenId(Integer agencyId, String code) {
        String appId;
        String appSecret;
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            WeChatPropertiesTwo propertiesTwo = weChatConfig.pa2Properties();
            appId = propertiesTwo.getAppId();
            appSecret = propertiesTwo.getAppSecret();
        } else {
            WeChatProperties properties = weChatConfig.paProperties();
            appId = properties.getAppId();
            appSecret = properties.getAppSecret();
        }
        AuthAccessToken authAccessToken = WeChatApiUtil.getWebAuthorizeAccesstoken(appId, appSecret, code);
        return authAccessToken.getOpenId();
    }

    @Override
    public UserInfo codeForUser(String code) {
        return null;
    }
}
