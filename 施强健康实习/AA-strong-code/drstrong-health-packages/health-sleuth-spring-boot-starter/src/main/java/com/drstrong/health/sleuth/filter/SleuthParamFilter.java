package com.drstrong.health.sleuth.filter;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.sleuth.constants.SleuthConstant;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.sleuth.wrapper.HeaderMapRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/4 10:41
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 101)
@Slf4j
public class SleuthParamFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String chain = request.getHeader(SleuthConstant.CALL_CHAIN);
        String serviceNameAndEnv = StrUtil.isNotBlank(chain) ? String.format("%s,%s", chain, TraceUtil.getServiceNameAndEnv()) : TraceUtil.getServiceNameAndEnv();
        HeaderMapRequestWrapper requestWrapper = new HeaderMapRequestWrapper(request);
        requestWrapper.addHeader(SleuthConstant.CALL_CHAIN, serviceNameAndEnv);
        filterChain.doFilter(requestWrapper, response);
    }
}
