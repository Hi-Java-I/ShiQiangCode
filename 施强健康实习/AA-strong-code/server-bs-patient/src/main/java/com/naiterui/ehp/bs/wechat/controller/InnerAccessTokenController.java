package com.naiterui.ehp.bs.wechat.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.wechat.properties.WeChatPropertiesTwo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.wechat.config.WeChatConfig;
import com.naiterui.ehp.bs.wechat.properties.WeChatProperties;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;

/**
 * @author zhoupeipei
 * @date 2019-06-14 15:10
 * @since 1.0.0
 */
@RequestMapping("inner/access")
@RestController
public class InnerAccessTokenController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerAccessTokenController.class);
    @Autowired
    WeChatConfig weChatConfig;

    @RequestMapping("refresh")
    public ResponseVO<Void> refreshAccessToken(String appId) throws Exception {
        WeChatProperties configProperties = weChatConfig.paProperties();
        WeChatPropertiesTwo configProperties2 = weChatConfig.pa2Properties();
        if (configProperties.getAppId().equals(appId)) {
            WeChatApiUtil.refreshAccessToken(configProperties.getAppId(), configProperties.getAppSecret(),false);
        } else if (configProperties2.getAppId().equals(appId)){
            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.pa2Properties();
            WeChatApiUtil.refreshAccessToken(configPropertiesTwo.getAppId(), configPropertiesTwo.getAppSecret(),false);
        } else {
            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.miniProgramProperties();
            WeChatApiUtil.refreshAccessToken(configPropertiesTwo.getAppId(), configPropertiesTwo.getAppSecret(),false);
        }
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @RequestMapping("appRefresh")
    public String appRefreshAccessToken(String appId, String appSecret) {
        return WeChatApiUtil.refreshAccessToken(appId, appSecret, false);
    }

    @RequestMapping("appRefreshV2")
    public String appRefreshAccessTokenV2(String appId, String appSecret, Boolean forceRefresh) {
        return WeChatApiUtil.refreshAccessToken(appId, appSecret, forceRefresh);
    }
}
