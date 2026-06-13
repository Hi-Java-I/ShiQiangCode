package com.drstrong.health.cure.util;

import java.util.HashMap;
import java.util.Map;

/**
 * @author lx
 * @date 2022/4/24 15:59
 */
public class ClientStyleUtil {

    public static Map<String, Object> getClientStyleMap(String content, String color, boolean isBold) {
        Map<String, Object> result = new HashMap<>(16);
        // 内容
        result.put("content", content);
        // 颜色
        result.put("color", color);
        // 加粗
        result.put("bold", isBold ? 1 : 0);
        return result;
    }

    /**
     * 黑色加粗样式
     *
     * @param content
     * @return {@link String}
     * @author lx
     * @date 2022/4/24 16:10
     */
    public static Map<String, Object> getBoldBlackClientStyleMap(String content) {
        return getClientStyleMap(content, "#666666", true);
    }

    public static String getBoldBlackClientStyleJsonStr(String content) {
        return JacksonUtils.toJsonString(getBoldBlackClientStyleMap(content));
    }
}
