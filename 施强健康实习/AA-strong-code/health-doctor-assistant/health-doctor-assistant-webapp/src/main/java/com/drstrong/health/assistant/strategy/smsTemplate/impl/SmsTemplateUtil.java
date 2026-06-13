package com.drstrong.health.assistant.strategy.smsTemplate.impl;

import cn.hutool.core.util.StrUtil;

/**
 * @Author: zsy
 * @Date: 2024/10/14 9:58
 */
public class SmsTemplateUtil {

    public static String replacePlaceholders(String template, String[] values) {
        if (StrUtil.isEmpty(template) || values == null || values.length == 0) {
            return template; // 返回原模板，如果为null
        }
        StringBuilder result = new StringBuilder();
        int length = template.length();
        int i = 0;
        while (i < length) {
            int start = template.indexOf("${", i);
            if (start == -1) {
                break; // 没有找到更多的占位符，结束
            }
            int end = template.indexOf("}", start);
            if (end == -1) {
                break; // 不匹配的占位符，结束
            }
            // 将占位符前的普通文本添加到结果中
            result.append(template, i, start);
            // 获取占位符中的数字
            String placeholder = template.substring(start + 2, end);
            try {
                int index = Integer.parseInt(placeholder) - 1; // 转换为0基索引
                if (index >= 0 && index < values.length) {
                    result.append(values[index]); // 替换占位符
                } else {
                    result.append("${").append(placeholder).append("}"); // 超出范围，保持占位符
                }
            } catch (NumberFormatException e) {
                result.append("${").append(placeholder).append("}"); // 无法解析数字，保持占位符
            }
            // 移动索引到占位符后面继续查找
            i = end + 1;
        }
        // 添加剩余部分
        result.append(template.substring(i));
        return result.toString();
    }

}
