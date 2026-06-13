package com.drstrong.health.uaa.service.alipay.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipayEncrypt;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipaySystemOauthTokenRequest;
import com.alipay.api.request.AlipayUserInfoShareRequest;
import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.alipay.api.response.AlipayUserInfoShareResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.alipay.properties.AliPayProperties;
import com.drstrong.health.uaa.alipay.result.DecryptMobileResult;
import com.drstrong.health.uaa.constant.AliPayConstant;
import com.drstrong.health.uaa.service.alipay.IAliPayApiService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class AliPayApiServiceImpl implements IAliPayApiService {

    @Autowired
    private AliPayProperties aliPayProperties;

    @Override
    public Result<AlipaySystemOauthTokenResponse> getOauthToken(String code) {
        log.info("IAliPayApiService.getOauthToken 获取授权令牌accessToken开始：param={}", code);
        AlipayClient alipayClient = getDefaultAliPayClient();
        AlipaySystemOauthTokenRequest request = new AlipaySystemOauthTokenRequest();
        request.setGrantType(AliPayConstant.GRANT_TYPE_AUTHORIZATION_CODE);
        request.setCode(code);
        AlipaySystemOauthTokenResponse response = null;
        try {
            response = alipayClient.execute(request);
        } catch (AlipayApiException e) {
            log.error("获取支付宝token失败，IAliPayApiService.getOauthToken exception. code={}", code, e);
        }
        log.info("IAliPayApiService.getOauthToken 获取授权令牌accessToken结束：result={}", response == null ? null : response.getBody());
        return Result.success(response);

    }

    @Override
    public Result<AlipayUserInfoShareResponse> getUserInfoShare(String accessToken) {
        log.info("IAliPayApiService.getUserInfoShare 获取用户基本信息开始：param={}", accessToken);
        AlipayClient alipayClient = getDefaultAliPayClient();
        AlipayUserInfoShareRequest request = new AlipayUserInfoShareRequest();
        AlipayUserInfoShareResponse response = null;
        try {
            response = alipayClient.execute(request, accessToken);
        } catch (AlipayApiException e) {
            log.error("获取支付宝用户信息失败，IAliPayApiService.getUserInfoShare exception. accessToken={}", accessToken, e);
        }
        log.info("IAliPayApiService.getUserInfoShare 获取用户基本信息开始：result={}", response == null ? null : response.getBody());
        return Result.success(response);
    }

    @Override
    public Result<String> decryptContent(String response) {
        log.info("IAliPayApiService.decryptContent 解密支付宝参数开始：param={}", response);
        if (StringUtils.isEmpty(response)) {
            log.error("IAliPayApiService.decryptContent 解密参数为空 response={}", response);
            return Result.failed("解密参数为空");
        }

        //1. 获取验签和解密所需要的参数
        Map<String, String> openApiResult = JSON.parseObject(response, new TypeReference<Map<String, String>>() {
        }, Feature.OrderedField);
        String sign = openApiResult.get(AliPayConstant.KEY_SIGN);
        String content = openApiResult.get(AliPayConstant.KEY_RESPONSE);

        //判断是否为加密内容
        boolean isDataEncrypted = !content.startsWith(AliPayConstant.DATA_ENCRYPTED_PREFIX);
        boolean signCheckPass = false;

        //2. 验签  如果是加密的报文则需要在密文的前后添加双引号
        String signVerifyKey = aliPayProperties.getAliPayPublicKey();
        String decryptKey = aliPayProperties.getDecryptKey();
        String signContent = isDataEncrypted ? AliPayConstant.QUOTATION + content + AliPayConstant.QUOTATION : content;

        try {
            signCheckPass = AlipaySignature.rsaCheck(signContent, sign, signVerifyKey, AliPayConstant.CHARSET_UTF8, AliPayConstant.SIGN_TYPE_RSA2);
        } catch (AlipayApiException e) {
            log.error("验签异常,IAliPayApiService.decryptContent signContent={}, sign={}", signContent, sign, e);
            return Result.failed("验签异常 sign check exception");
        }
        if (!signCheckPass) {
            log.error("验签不通过,IAliPayApiService.decryptContent signContent={}, sign={}", signContent, sign);
            return Result.failed("验签不通过 sign check fail");
        }

        //3. 解密
        String plainData = content;
        if (isDataEncrypted) {
            try {
                plainData = AlipayEncrypt.decryptContent(content, AliPayConstant.SIGN_TYPE_AES, decryptKey, AliPayConstant.CHARSET_UTF8);
            } catch (AlipayApiException e) {
                log.error("IAliPayApiService.decryptContent 解密支付宝参数异常，content={}", content, e);
                return Result.failed("解密支付宝参数异常 decrypt exception");
            }
        }
        log.info("IAliPayApiService.decryptContent 解密支付宝参数结束：result={}", plainData);
        return Result.of(plainData, ResultStatus.SUCCESS.getCode(), ResultStatus.SUCCESS.getMessage(), true);
    }

    @Override
    public Result<String> decryptMobile(String encryptedData) {
        Result<String> result = decryptContent(encryptedData);
        if (result.isSuccess()) {
            DecryptMobileResult decryptMobileResult = JSON.parseObject(result.getData(), DecryptMobileResult.class);
            if (decryptMobileResult != null && StringUtils.isNotEmpty(decryptMobileResult.getMobile())) {
                log.info("IAliPayApiService.decryptMobile 解密支付宝手机号结果：mobile={}", decryptMobileResult.getMobile());
                return Result.of(decryptMobileResult.getMobile(), ResultStatus.SUCCESS.getCode(), ResultStatus.SUCCESS.getMessage(), true);
            }
        }
        return result;
    }

    private AlipayClient getDefaultAliPayClient() {
        return new DefaultAlipayClient(AliPayConstant.SERVER_URL, aliPayProperties.getAppId(),
                aliPayProperties.getAppPrivateKey(), AliPayConstant.FORMAT_JSON, AliPayConstant.CHARSET_GBK,
                aliPayProperties.getAliPayPublicKey(), AliPayConstant.SIGN_TYPE_RSA2);
    }

}
