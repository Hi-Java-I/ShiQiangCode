package com.drstrong.health.uaa.service.login;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;

import java.util.List;

public interface ILoginService {
    default Result<LoginResult> byPassword(Login login) {
        throw new UnsupportedOperationException("暂未支持密码登录方式");
    }

    default Result<LoginResult> byMobile(Login login) {
        throw new UnsupportedOperationException("暂未支持手机验证码登录方式");
    }

    default Result<LoginResult> byWeChatMobile(Login login) {
        throw new UnsupportedOperationException("暂未支持微信手机登录方式");
    }

    default Result<LoginResult> byAliPayMobile(Login login) {
        throw new UnsupportedOperationException("暂未支持支付宝手机登录方式");
    }

    default Result<LoginResult> byWeChatAuth(Login login) {
        throw new UnsupportedOperationException("暂未支持微信授权登录方式");
    }

    default Result<LoginResult> byWeChatBind(Login login) {
        throw new UnsupportedOperationException("暂未支持微信绑定手机登录方式");
    }

    default Result<LoginResult> byAppleId(Login login) {
        throw new UnsupportedOperationException("暂未支持苹果登录方式");
    }

    Result<Void> logout();

    Result<Void> logoutByLoginId(Long ucUserId);

    default Result<Void> batchLogoutByLoginId(List<Long> ucUserIds) {
        throw new UnsupportedOperationException("暂未支持");
    }
}
