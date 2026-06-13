package com.drstrong.health.common.utils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 用于复制HttpServletRequest中的请求头信息
 * <p/> 注意线程安全性
 *
 * @author liuqiuyi
 * @date 2025/9/15 9:25
 */
public class HeaderCopyRequestWrapper extends HttpServletRequestWrapper {
    private final Map<String, String> headers = new HashMap<>();

    public HeaderCopyRequestWrapper(HttpServletRequest request) {
        super(request);
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            headers.put(name, request.getHeader(name));
        }
    }

    @Override
    public String getHeader(String name) {
        return headers.getOrDefault(name, super.getHeader(name));
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        return Collections.enumeration(headers.keySet());
    }
}


