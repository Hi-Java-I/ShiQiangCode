package cn.strong.letao.work.order.config;

import cn.strong.common.base.Result;
import cn.strong.common.enums.CommonErrorCode;
import cn.strong.letao.work.order.utils.ResponseUtil;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;


@Slf4j
//@WebFilter(filterName = "privateChatEventAuthFilter", urlPatterns = PrivateChatWorkOrderEventController.URL_PREFIX + "/*")
public class PrivateChatEventAuthFilter implements Filter {

    @Resource
    private WorkOrderProperties workOrderProperties;

    public static final String URL_PREFIX = "/api/work-order/private-chat/event";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
        String path = httpServletRequest.getServletPath();

        if (path.startsWith(URL_PREFIX)) {
            String token = httpServletRequest.getHeader("Authorization");
            if (!workOrderProperties.getInterfaceWithAccessToken().equals(token)) {
                log.info("鉴权不通过, token: {}", token);
                ResponseUtil.response(servletResponse, Result.error(CommonErrorCode.UNAUTHORIZED));
                return;
            }
        }

        filterChain.doFilter(servletRequest, servletResponse);
    }


}
