package com.drstrong.health.uaa.service.login;

import com.drstrong.health.uaa.dto.response.login.LoginResultResponse;

public interface IInternalLoginService {
    String login(String clientIp, Integer accountType, Long ucUserId);

    void internalLogout(String remoteAddr, Integer accountType, String tokenValue);

    void internalLogoutById(String remoteAddr, Integer accountType, Long cmsId);

    LoginResultResponse mutualRecognition(String token, Integer platformType);
}
