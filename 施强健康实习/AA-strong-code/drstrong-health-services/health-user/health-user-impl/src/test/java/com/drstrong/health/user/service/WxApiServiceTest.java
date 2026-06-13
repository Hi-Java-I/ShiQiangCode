//package com.drstrong.health.user.service;
//
//import com.drstrong.health.redis.utils.RedisUtils;
//import com.drstrong.health.user.config.wx.WeChatConfig;
//import com.drstrong.health.user.constants.WeChatCache;
//import com.drstrong.health.user.enums.AgencyEnum;
//import com.drstrong.health.user.properties.wx.WeChatProperties;
//import com.drstrong.health.user.properties.wx.WeChatPropertiesTwo;
//import com.drstrong.health.user.service.patient.IPatientService;
//import com.drstrong.health.user.service.wexin.WxApiService;
//import com.google.common.collect.Lists;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Assert;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
///**
// * WxApiService Tester.
// *
// * @author Mars
// * @version 1.0
// */
//@SpringBootTest
//@Slf4j
//@ActiveProfiles("test")
//class WxApiServiceTest {
//
//    @Autowired
//    private WxApiService wxApiService;
//
//    @Autowired
//    private RedisUtils redisUtils;
//
//    @Autowired
//    private WeChatConfig weChatConfig;
//
//    @Test
//    void testGetAccessToken() throws Exception {
//        Integer agencyId = AgencyEnum.TONGLU.getCode();
//        String accessToken = wxApiService.getAccessToken(agencyId, false);
//        log.info("testGetAccessToken accessToken={}", accessToken);
//
//        String appId = null;
//        if (AgencyEnum.TONGLU.getCode().equals(agencyId)) {
//            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.pa2Properties();
//            appId = configPropertiesTwo.getAppId();
//        } else if (AgencyEnum.HAINAN.getCode().equals(agencyId)) {
//            WeChatProperties configProperties = weChatConfig.paProperties();
//            appId = configProperties.getAppId();
//        }
//        String cacheAccessToken = (String) redisUtils.get(WeChatCache.accessTokenKey(appId));
//        log.error("cacheAccessToken = {}", cacheAccessToken);
//        Assert.assertEquals(accessToken, cacheAccessToken);
//    }
//
//    @Test
//    void testDelAccessToken1() throws Exception {
//        Integer agencyId = AgencyEnum.HAINAN.getCode();
//
//        String appId = null;
//        if (AgencyEnum.TONGLU.getCode().equals(agencyId)) {
//            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.pa2Properties();
//            appId = configPropertiesTwo.getAppId();
//        } else if (AgencyEnum.HAINAN.getCode().equals(agencyId)) {
//            WeChatProperties configProperties = weChatConfig.paProperties();
//            appId = configProperties.getAppId();
//        }
//
////        redisUtils.del(WeChatCache.accessTokenKey(appId));
//        Object obj = redisUtils.get(WeChatCache.accessTokenKey(appId));
//        log.error("obj = {}", obj);
//    }
//
//    @Test
//    void testDelAccessToken2() throws Exception {
//        Integer agencyId = AgencyEnum.TONGLU.getCode();
//
//        String appId = null;
//        if (AgencyEnum.TONGLU.getCode().equals(agencyId)) {
//            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.pa2Properties();
//            appId = configPropertiesTwo.getAppId();
//        } else if (AgencyEnum.HAINAN.getCode().equals(agencyId)) {
//            WeChatProperties configProperties = weChatConfig.paProperties();
//            appId = configProperties.getAppId();
//        }
////        redisUtils.del(WeChatCache.accessTokenKey(appId));
//        Object obj = redisUtils.get(WeChatCache.accessTokenKey(appId));
//        log.error("obj = {}", obj);
//    }
//
//
//
//    @Test
//    void refreshAccessTokenTest() throws Exception {
//
//        Integer agencyId = AgencyEnum.TONGLU.getCode();
//
//        List<String> list = Lists.newArrayList();
//        final ExecutorService pool = Executors.newFixedThreadPool(10);
//        for (int i = 0; i < 10; i++) {
//            pool.execute(() -> {
//                String accessToken = wxApiService.getAccessToken(agencyId, true);
//                list.add(accessToken);
//            });
//        }
//
//        Thread.sleep(10000);
//        list.forEach(System.out::println);
//
//        System.out.println("size = " + list.size());
//        Set<String> set = new HashSet<>(list);
//        System.out.println("size2 = " + set.size());
//
//    }
//
//}
