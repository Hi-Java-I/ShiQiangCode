package com.drstrong.health.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @Author Zan
 * @Create 2025/11/18 16:34
 * @ClassName: SmsCommonUtil
 * @Description : 短信通用工具类
 */
@Slf4j
public class SmsCommonUtil {

    /**
     * 编码参数（特别是时间字段）
     */
    public static String encodeParam(String param) {
        if (param == null) {
            return "";
        }
        try {
            return URLEncoder.encode(param, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            log.error("参数编码失败: {}", param, e);
            return param; // 编码失败返回原值
        }
    }

    /**
     * 解码参数
     */
    public static String decodeParam(String param) {
        if (param == null) {
            return "";
        }
        try {
            return URLDecoder.decode(param, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            log.error("参数解码失败: {}", param, e);
            return param; // 解码失败返回原值
        }
    }

    /**
     * 检查参数是否需要编码（包含特殊字符）
     */
    public static boolean needEncode(String param) {
        return param != null && (param.contains(":") || param.contains(" ") || param.contains("&"));
    }
}
