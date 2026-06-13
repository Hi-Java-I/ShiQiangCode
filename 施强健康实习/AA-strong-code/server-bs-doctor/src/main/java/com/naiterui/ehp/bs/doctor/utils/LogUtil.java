package com.naiterui.ehp.bs.doctor.utils;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogUtil {
    private static final Logger log = LoggerFactory.getLogger(LogUtil.class);

    /**
     * 打印裁剪后的日志
     *
     * @param message  日志信息前缀
     * @param object   要打印的对象
     * @param maxLength 最大长度限制
     */
    public static void logTrimmedResponse(String message, Object object, int maxLength) {
        try {
            if (object != null) {
                String logContent = JSON.toJSONString(object);
                if (logContent.length() > maxLength) {
                    logContent = logContent.substring(0, maxLength) + "...(省略)";
                }
                log.info("{}{}", message, logContent);
            } else {
                log.info("{}null", message);
            }
        } catch (Exception e) {
            log.warn("日志打印异常: {}", message, e);
        }
    }
}
