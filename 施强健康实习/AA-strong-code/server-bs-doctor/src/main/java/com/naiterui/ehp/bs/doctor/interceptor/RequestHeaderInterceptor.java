package com.naiterui.ehp.bs.doctor.interceptor;

import com.naiterui.ehp.bs.doctor.holder.RequestContextHolder;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class RequestHeaderInterceptor implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        Map<String, String> headers = new HashMap<>();

        // 获取请求头信息并保存到 Map 中
        Enumeration<String> headerNames = httpRequest.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.put(headerName, httpRequest.getHeader(headerName));
        }

        // 将请求头保存到上下文
        RequestContextHolder.setHeaders(headers);

        try {
            chain.doFilter(request, response);
        } finally {
            // 确保请求结束后清理上下文
            RequestContextHolder.clear();
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}
