package com.drstrong.health.common.utils;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zws
 * 文件工具类
 */
public class FileUtil {

    private static final Integer DEFAULT_NAME_LENGTH = 10;

    /**
     * 根据路径获取文件默认名
     */
    public static String getDefaultName(String fileUrl, Integer length) {
        if (length < 0) {
            return null;
        }
        String[] pathSplit = fileUrl.split(StringPool.SLASH);
        String defaultName = pathSplit.length == 0 ? "" : pathSplit[pathSplit.length - 1];
        defaultName = CharSequenceUtil.isEmpty(defaultName) ? defaultName : defaultName.split("\\.")[0];
        return defaultName.length() > length ? defaultName.substring(0, length) : defaultName;
    }

    /**
     * 根据路径获取文件默认名
     */
    public static String getDefaultName(String fileUrl) {
        return getDefaultName(fileUrl, DEFAULT_NAME_LENGTH);
    }
}
