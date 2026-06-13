package com.drstrong.health.third.party.tax.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.third.party.service.IAuthService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import static junit.framework.TestCase.assertTrue;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 15:08
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class LinLongAuthServiceImplTest {

    /**
     * mju5rLJlpwXheliBwnrrRU12ySsdEuOI/NxpuViVlbVFjYofzQsC2SUiXmIHCEQm
     * {"code":200,"data":"eyJhbGciOiJIUzUxMiJ9.eyJsb2dpbkFjY291bnQiOiIxODc3MjgwMjEwNiIsImFwcElkIjoiNzc3NzM0NDQ2IiwiYXBwU2VjdXJpdHkiOiJsTHlLMjAyMjAxMDFUMDg4IiwicGxhdGZvcm1JZCI6MSwidHlwZSI6MCwidXNlck5hbWUiOiLog6Hnp4Dpm6giLCJleHAiOjE2NjM4MzMyMTYsInVzZXJJZCI6OTh9._F_dF1duIjJ6GM2E6Y0X5-4KRs9fAqrcNKZMX451y-Q_0O76i286AkxlJk4mXxXg4BfGpENG73EuuSACOZmF_A","message":"操作成功"}
     */

    @Resource(name = "linLongAuthServiceImpl")
    private IAuthService linLongAuthServiceImpl;

    @Test
    public void testGetAccessToken() {
        // Act
        String accessToken = linLongAuthServiceImpl.getAccessToken();

        // Assert
        assertTrue(CharSequenceUtil.isNotEmpty(accessToken));
    }

    @Test
    public void testRefreshAccessToken() {
        // Act
        String accessToken = linLongAuthServiceImpl.refreshToken();

        // Assert
        assertTrue(CharSequenceUtil.isNotEmpty(accessToken));
    }
}
