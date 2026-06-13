package com.drstrong.health.common.utils;

import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * mvc 请求 RequestAttributes 复制工具类
 *
 * @author liuqiuyi
 * @date 2025/9/15 9:28
 */
public class RequestAttributesCopyUtils {

    /**
     * 拷贝请求头并返回新 ServletRequestAttributes
     *
     * @param original 原始 ServletRequestAttributes
     * @return 仅包含请求头信息的新对象
     */
    public static ServletRequestAttributes copyHeaders(ServletRequestAttributes original) {
        if (original == null) {
            return null;
        }
        // 使用自定义 Wrapper 封装原始请求头
        HttpServletRequest wrappedRequest = new HeaderCopyRequestWrapper(original.getRequest());
        // 生成新的 ServletRequestAttributes
        return new ServletRequestAttributes(wrappedRequest);
    }
}
