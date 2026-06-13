package com.drstrong.health.uaa.service.login.base;


import com.drstrong.health.uaa.enumeration.LoginTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class BaseLoginFactory {
    @Resource(name = "mobileBaseLoginServiceImpl")
    private IBaseLoginService mobileBaseLoginService;

    @Resource(name = "mobileWeChatLoginServiceImpl")
    private IBaseLoginService mobileWeChatLoginService;

    @Resource(name = "mobileAliPayLoginServiceImpl")
    private IBaseLoginService mobileAliPayLoginService;

    @Resource(name = "passwordBaseLoginServiceImpl")
    private IBaseLoginService passwordBaseLoginService;

    public IBaseLoginService getServiceByLoginType(Integer loginType) {
        LoginTypeEnum loginTypeEnum = LoginTypeEnum.getLoginTypeEnumByValue(loginType);
        if (loginTypeEnum == null) {
            throw new UnsupportedOperationException("不支持的登录方式");
        }
        // 微信授权和微信手机登录都需要校验手机，实则就是手机登录不过需要绑定用户信息
        switch (loginTypeEnum) {
            case MOBILE:
                return mobileBaseLoginService;
            case PASSWORD:
                return passwordBaseLoginService;
            case WECHAT:
                return mobileWeChatLoginService;
            case ALIPAY:
                return mobileAliPayLoginService;
            default:
                throw new UnsupportedOperationException("不支持的登录方式");
        }
    }
}
