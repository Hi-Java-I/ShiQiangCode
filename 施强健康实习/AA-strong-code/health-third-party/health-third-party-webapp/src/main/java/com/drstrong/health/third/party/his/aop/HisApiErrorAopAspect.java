package com.drstrong.health.third.party.his.aop;

import com.drstrong.health.third.party.his.model.HisResult;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 提供给his接口的统一异常处理切面
 *
 * @author liuqiuyi
 * @date 2023/4/11 16:28
 */
@Slf4j
@Aspect
@Component
public class HisApiErrorAopAspect {

    @Pointcut("@within(com.drstrong.health.third.party.his.aop.HisApiError)")
    public void servicePointcut() {
    }

    @Around("servicePointcut()")
    public Object aroundAdvice(ProceedingJoinPoint pi) {
        try {
            return pi.proceed();
        } catch (Throwable throwable) {
            log.error("HIS方调用我们的接口出现异常，异常信息为：", throwable);
            return HisResult.fail(throwable.toString());
        }
    }
}
