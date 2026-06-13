package com.drstrong.health.uaa.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

@Aspect
@Component
public class ControllerAspect {
    private static final Logger log = LoggerFactory.getLogger(ControllerAspect.class);

    @Around("execution(public * com.drstrong.health.uaa.*.*Controller.*(..))")
    public Object before(ProceedingJoinPoint point) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        Object result = null;
        if (null != attributes) {
            HttpServletRequest request = attributes.getRequest();
            Object[] args = point.getArgs();
            log.info("====================REQUEST INFO START====================");
//            log.info("==REMOTE ADDRESS  : [{}]{}", getHostName(request.getRemoteAddr()), request.getRemoteAddr());
            log.info("==REQUEST URL:[{}]{}, REQUEST CLASS METHOD PARAM: {}.{}, param:{}",
                    request.getMethod(), request.getRequestURL(),
                    point.getSignature().getDeclaringTypeName(), point.getSignature().getName(),
                    Arrays.toString(point.getArgs()));
            long startTime = System.currentTimeMillis();
            result = point.proceed(args);
            log.info("==HANDLING TIME   : {} ms", System.currentTimeMillis() - startTime);
            log.info("=====================REQUEST INFO END======================");
        }
        return result;
    }

    private String getHostName(String ip) {
        try {
            InetAddress inetAddress = InetAddress.getByName(ip);
            return inetAddress.getHostName();
        } catch (UnknownHostException e) {
            return ip;
        }
    }
}
