package com.drstrong.health.assistant.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DesensitizationUtils {

    // 脱敏 URL 的方法
    public static String desensitizeURL(String input) {
        // 正则表达式匹配 URL
        String regex = "(https?://\\S+)";

        // 使用正则表达式进行替换
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        // 将所有匹配到的 URL 替换为 "****"
        return matcher.replaceAll("****");
    }
}
