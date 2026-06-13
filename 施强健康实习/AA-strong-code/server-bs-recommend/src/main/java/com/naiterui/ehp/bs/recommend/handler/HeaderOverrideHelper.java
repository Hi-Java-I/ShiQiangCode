package com.naiterui.ehp.bs.recommend.handler;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.*;

public class HeaderOverrideHelper {

    // 存储原始请求属性对象
    private static final ThreadLocal<ServletRequestAttributes> ORIGINAL_ATTRIBUTES = new ThreadLocal<>();

    // 存储需要覆盖的请求头
    private static final ThreadLocal<Map<String, String>> OVERRIDE_HEADERS = new ThreadLocal<>();

    /**
     * 设置请求头覆盖值
     * @param headerName 请求头名称
     * @param headerValue 请求头值
     */
    public static void setHeaderOverride(String headerName, String headerValue) {
        Map<String, String> headers = OVERRIDE_HEADERS.get();
        if (headers == null) {
            headers = new HashMap<>();
            OVERRIDE_HEADERS.set(headers);
        }
        headers.put(headerName, headerValue);
    }

    /**
     * 启动请求头覆盖
     */
    public static void startHeaderOverride() {
        try {
            // 保存原始请求属性
            ServletRequestAttributes originalAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            ORIGINAL_ATTRIBUTES.set(originalAttributes);

            // 创建包装请求对象
            HttpServletRequest originalRequest = originalAttributes.getRequest();
            HeaderOverrideWrapper wrappedRequest = new HeaderOverrideWrapper(originalRequest);

            // 添加覆盖的请求头
            Map<String, String> overrideHeaders = OVERRIDE_HEADERS.get();
            if (overrideHeaders != null) {
                for (Map.Entry<String, String> entry : overrideHeaders.entrySet()) {
                    wrappedRequest.addHeader(entry.getKey(), entry.getValue());
                }
            }

            // 创建新的请求属性
            ServletRequestAttributes newAttributes = new ServletRequestAttributes(wrappedRequest, originalAttributes.getResponse());

            // 设置到当前线程
            RequestContextHolder.setRequestAttributes(newAttributes);
        } catch (Exception e) {
            // 处理异常
            throw new RuntimeException("Failed to start header override", e);
        }
    }

    /**
     * 结束请求头覆盖
     */
    public static void endHeaderOverride() {
        try {
            // 恢复原始请求属性
            ServletRequestAttributes originalAttributes = ORIGINAL_ATTRIBUTES.get();
            if (originalAttributes != null) {
                RequestContextHolder.setRequestAttributes(originalAttributes);
            }
        } finally {
            // 清理ThreadLocal
            ORIGINAL_ATTRIBUTES.remove();
            OVERRIDE_HEADERS.remove();
        }
    }

    /**
     * 自定义HttpServletRequest包装器
     */
    private static class HeaderOverrideWrapper extends HttpServletRequestWrapper {
        private final Map<String, String> customHeaders = new HashMap<>();

        public HeaderOverrideWrapper(HttpServletRequest request) {
            super(request);
        }

        public void addHeader(String name, String value) {
            customHeaders.put(name, value);
        }

        @Override
        public String getHeader(String name) {
            if (customHeaders.containsKey(name)) {
                return customHeaders.get(name);
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new HashSet<>(Collections.list(super.getHeaderNames()));
            names.addAll(customHeaders.keySet());
            return Collections.enumeration(names);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (customHeaders.containsKey(name)) {
                return Collections.enumeration(Collections.singletonList(customHeaders.get(name)));
            }
            return super.getHeaders(name);
        }
    }
}
