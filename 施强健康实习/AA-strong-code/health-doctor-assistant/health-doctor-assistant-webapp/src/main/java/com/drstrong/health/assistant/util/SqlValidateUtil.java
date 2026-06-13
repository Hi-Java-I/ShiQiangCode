package com.drstrong.health.assistant.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author liping
 * @since 2022/3/31
 */
public class SqlValidateUtil {

    public static final String escapeChar = "/";

    /**
     * sql模糊查询特殊字符(\,%和_)处理
     * @param str
     * @return
     */
    public static String paramDeal(String str) {
        if (StringUtils.isNotBlank(str)) {
            str = str.trim();
            str = str.replaceAll("'", escapeChar + "'")
                    .replaceAll(escapeChar, escapeChar + escapeChar)
                    .replaceAll("%", escapeChar + "%")
                    .replaceAll("_", escapeChar + "_");
        }
        return str;
    }

}
