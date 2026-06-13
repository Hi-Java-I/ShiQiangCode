//package com.drstrong.health.common.utils;
//
//import cn.hutool.core.util.RandomUtil;
//import com.drstrong.health.common.constant.GlobalConstant;
//import org.springframework.core.env.Environment;
//
///**
// * @author zhaoyingjie@cnstrong.cn
// * @data 2022/7/28 19:38
// */
//public class TraceUtil {
//    public static final String APPLICATION_NAME_KEY = "spring.application.name";
//    public static final Integer REQUEST_ID_LENGTH = 32;
//    private TraceUtil() {
//
//    }
//
//    // 生成requestId的策略
//    public static String generateRequestId() {
//        return RandomUtil.randomString(REQUEST_ID_LENGTH);
//    }
//
//    public static String getCurrentServiceName() {
//        try {
//            return SpringContextHolder.getBean(Environment.class).getProperty(APPLICATION_NAME_KEY, GlobalConstant.UNKNOWN);
//        } catch (Exception e) {
//            return GlobalConstant.UNKNOWN;
//        }
//    }
//
//    public static String getCurrentEnv() {
//        return System.getProperty(GlobalConstant.ENV_KEY, GlobalConstant.UNKNOWN);
//    }
//
//    public static String getServiceNameAndEnv() {
//        return String.format("%s(%s)", getCurrentServiceName(), getCurrentEnv());
//    }
//}
