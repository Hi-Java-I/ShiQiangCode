package com.drstrong.health.uaa.service.wechat;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.wechat.result.Code2Session;
import com.drstrong.health.uaa.wechat.result.WeChatAccessToken;
import com.drstrong.health.uaa.wechat.result.WeChatUserInfo;

public interface IWeChatApiService {
    Result<Code2Session> getWeChatAppletAuthorizeAccessToken(String code);

    Result<WeChatAccessToken> getAppAuthorizeAccessToken(String code);

    Result<WeChatUserInfo> getAppUserInfo(String accessToken, String openId);
}
