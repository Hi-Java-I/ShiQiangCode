package com.drstrong.health.third.party.aop;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.parse.ParseContext;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import com.drstrong.health.third.party.route.service.IRouteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Aspect
@Component
public class RouteAop {

    @Autowired
    IRouteService routeService;
    @Autowired
    ParseContext parseContext;

    @Pointcut("@annotation(com.drstrong.health.third.party.route.parse.annotation.Route)")
    public void servicePointcut(){
        log.info("开始切面");
    }

    @Before("servicePointcut()")
    public void beforeAdvice(JoinPoint jointPoint) {
        try {
            Route route = getRouteAnnotation(jointPoint);
            if (route == null || !routeService.getValidLock()) {
                return;
            }
            Object[] args = jointPoint.getArgs();
            String env = getEnv(args, route);
            List<String> split = CharSequenceUtil.split(env, ":");
            log.info("从缓存获取回调参数：{}", split);
            if (CollUtil.isNotEmpty(split)) {
                if (split.size() == 1) {
                    args = setEnvToArgs(split.get(0), "", args);
                } else {
                    args = setEnvToArgs(split.get(0), split.get(1), args);
                }
            }
        }catch (Exception e){
            log.error("beforeAdvice error ：{}",e);
            return;
        }
    }

    private Route getRouteAnnotation(JoinPoint jointPoint){
        Signature signature = jointPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        return methodSignature.getMethod().getAnnotation(Route.class);
    }

    private String getEnv(Object[] args, Route route){
        RouteCallbackRequest request = (RouteCallbackRequest) args[0];
        IParseStrategy strategy = parseContext.getStrategy(route.callbackType());
        String key = strategy.parseRequest(request);
        return routeService.getMapping(key);
    }

    private Object[] setEnvToArgs(String env, String targetEnv, Object[] args){
        if(StringUtils.isBlank(env)){
            return args;
        }
        RouteCallbackRequest parseResultRequest = (RouteCallbackRequest) args[0];
        parseResultRequest.setEnv(env);
        parseResultRequest.setTargetEnv(targetEnv);
        args[0] = parseResultRequest;
        return args;
    }

}
