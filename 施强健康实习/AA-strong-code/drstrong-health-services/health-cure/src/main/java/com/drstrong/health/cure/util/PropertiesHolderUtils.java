package com.drstrong.health.cure.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * @author lx
 * @date 2021/12/22 10:15
 */
@Slf4j
public class PropertiesHolderUtils {
    private static final String IM_MSG_PROPERTIES = "config/im-msg.properties";

    /**
     * 缓存配置文件里的值集合
     */
    private static Map<String, HashMap<String, String>> valueMap = new HashMap<>();

    /**
     * 缓存配置文件的值
     *
     * @param propName 配置文件名称
     */
    private static void cacheProperties(String propName) {
        try {
            Properties properties = PropertiesLoaderUtils.loadAllProperties(propName);
            if (properties != null) {
                HashMap<String, String> map = new HashMap<>();
                Enumeration<Object> keys = properties.keys();
                while (keys.hasMoreElements()) {
                    String key = (String) keys.nextElement();
                    map.put(key, properties.getProperty(key));
                }
                valueMap.put(propName, map);
            }
        } catch (IOException e) {
            log.error("load [{}] properties file failed", propName, e);
        }
    }

    /**
     * 从缓存中获取值 如果没有则重新读取文件
     */
    public static String getProperty(String key, String propName) {
        if (!valueMap.containsKey(propName)) {
            cacheProperties(propName);
        }

        HashMap<String, String> map = valueMap.get(propName);
        if (map.containsKey(key)) {
            return map.get(key);
        }
        return "";
    }

    /**
     * 从im-msg.properties配置文件中获取信息
     *
     * @param key
     * @return {@link String}
     * @author lx
     * @date 2021/12/22 16:30
     */
    public static String getPropertyFromImMsg(String key) {
        return getProperty(key, IM_MSG_PROPERTIES);
    }

}
