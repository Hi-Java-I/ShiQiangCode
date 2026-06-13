package com.drstrong.health.third.party.service;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:50
 */
public interface IAuthService {
    String getAccessToken();

    String refreshToken();
}
