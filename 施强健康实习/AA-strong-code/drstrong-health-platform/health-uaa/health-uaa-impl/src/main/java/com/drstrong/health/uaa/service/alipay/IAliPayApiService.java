package com.drstrong.health.uaa.service.alipay;

import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.alipay.api.response.AlipayUserInfoShareResponse;
import com.drstrong.health.common.model.Result;

public interface IAliPayApiService {

    /**
     * https://opendocs.alipay.com/open/02ailc
     * 根据code获取授权令牌accessToken
     *
     * @param code
     * @return
     */
    Result<AlipaySystemOauthTokenResponse> getOauthToken(String code);

    /**
     * https://opendocs.alipay.com/open/02aild
     * 根据accessToken获取用户基本信息
     * PS：由于流程上未授权获取会员信息，所以暂时这个接口获取不到信息  都会报错授权令牌无效
     *
     * @param accessToken
     * @return
     */
    Result<AlipayUserInfoShareResponse> getUserInfoShare(String accessToken);

    /**
     * https://opendocs.alipay.com/common/02mse3
     * Java 解密
     *
     * @param response
     * @return
     */
    Result<String> decryptContent(String response);

    /**
     * https://opendocs.alipay.com/common/02mse3
     * Java 解密
     *
     * @param encryptedData
     * @return
     */
    Result<String> decryptMobile(String encryptedData);
}
