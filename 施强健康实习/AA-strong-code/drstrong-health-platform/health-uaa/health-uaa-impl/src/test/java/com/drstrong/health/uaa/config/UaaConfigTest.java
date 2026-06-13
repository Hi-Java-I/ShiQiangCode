package com.drstrong.health.uaa.config;

import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.alipay.api.response.AlipayUserInfoShareResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.service.alipay.IAliPayApiService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
// @RunWith(SpringRunner.class)
public class UaaConfigTest {

    @Autowired
    private IAliPayApiService aliPayApiService;

    @Test
    public void testConfig() {

        // 获取oauthToken1
        log.info("===================================================");
        log.info("===================================================");
        log.info("===================================================");
        String code = "35bf998de3044441bbef0d019b14SX53";
        Result<AlipaySystemOauthTokenResponse> oauthToken = aliPayApiService.getOauthToken(code);
        AlipaySystemOauthTokenResponse data = oauthToken.getData();
        log.info("===================================================");
        log.info("===================================================");
        log.info("===================================================");

        // 获取用户信息1
        Result<AlipayUserInfoShareResponse> infoShare = aliPayApiService.getUserInfoShare(data.getAccessToken());
        log.info("===================================================");
        log.info("===================================================");
        log.info("===================================================");

        /*// 获取oauthToken2
        String authCode = "d0a8946b6f284c198492e36dfc7dSE53";
        Result<AlipaySystemOauthTokenResponse> authCodeToken = aliPayApiService.getOauthToken(authCode);
        AlipaySystemOauthTokenResponse authData = authCodeToken.getData();
        System.out.println(authData);
        log.info("获取oauthToken2:{}", authData.getBody());
        log.info("===================================================");

        // 获取用户信息2
        Result<AlipayUserInfoShareResponse> authDataInfoShare = aliPayApiService.getUserInfoShare(authData.getAccessToken());
        log.info("获取用户信息2:{}", infoShare.getData().getBody());
        log.info("===================================================");*/

        // 解密
        String encryptedData = "{\"response\":\"4jP7Q3z5HF6DJ/agc+se3rt++vINZlyrB/wemV1Kt0c3kRi8l7F/NvJclhCHVskIsP7UzXWVfkHF+sTnegG+Tg==\",\"sign\":\"DCCYZHm5XyFPuVk6A/lgGfpou8PuZcgRNUtSDSlTJ+kiBrGqrUwoR0LKCgg9VaN5N54/Ap/T7XXhpt0AlVQLPw0Mz6LxfLeoAQW1NCw3rh9qKYc1q/740z0rtwdVc59/H+b9H+4NVVcBqRvtRK/TUQMSXf+lYnb7ajk6sAP00An5u1/fWShEpcvihRUL4RZ+eBo4hZ5HxNGy8AI9VJ1gKGHzziPxNJEvLl9kX/hV21cuvug3risn85stgozgGQiwafHwrol2Eyx6qmEaAWLBnrMFv9ErHvRx2HclqmsYu40s9rufCkxrSlqS51+EtTnIp+BiclylUO7OgKMyC4biig==\"}";
        Result<String> decryptContent = aliPayApiService.decryptMobile(encryptedData);
        log.info("解密:{}", decryptContent.getData());
        log.info("===================================================");


        // Act
        //String result = uaaConfig.getConfig();

        // Assert
        //assertEquals(result, "test");
    }
}
