package com.drstrong.health.order.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.regex.Pattern.compile;

/**
 * @ClassName: StringUtil
 * @Author:fant
 * @Description: 常见字符传校验规则
 * @Date:Create in 13:57 2021/12/31
 * @version: V1.0
 */
public class StringUtil {

    private StringUtil() {}

    /**
     * 判断字符串是不是数字
     *
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = compile("^(\\-|\\+)?\\d+(\\.\\d+)?$");
        return pattern.matcher(str).matches();
    }
}
