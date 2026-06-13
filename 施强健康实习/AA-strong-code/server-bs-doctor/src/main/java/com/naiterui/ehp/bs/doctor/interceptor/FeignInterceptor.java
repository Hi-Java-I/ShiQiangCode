package com.naiterui.ehp.bs.doctor.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;


public class FeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (requestAttributes == null) {
            return;
        }

        HttpServletRequest httpServletRequest = requestAttributes.getRequest();
        //设置tokenid
        requestTemplate.header("token", httpServletRequest.getHeader("token"));
        requestTemplate.header("_u", httpServletRequest.getHeader("_u"));
        requestTemplate.header("_r", httpServletRequest.getHeader("_r"));
    }
}
