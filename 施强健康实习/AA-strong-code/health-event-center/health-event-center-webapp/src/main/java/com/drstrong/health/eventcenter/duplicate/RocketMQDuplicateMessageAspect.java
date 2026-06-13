package com.drstrong.health.eventcenter.duplicate;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/8/3 12:07
 */
@Aspect
@Component
@Slf4j
public class RocketMQDuplicateMessageAspect {

    @Autowired
    private DuplicateMessageChecker duplicateMessageChecker;

    @Value(value = "${duplicate.switch:true}")
    private Boolean duplicateSwitch;

//    @Around("execution(* com.drstrong.health.eventcenter..*.*(com.drstrong.health.common.mq.BaseMessage))")
    @Around("execution(* org.apache.rocketmq.spring.core.RocketMQListener+.onMessage(..)) && args(message)")
    public Object aroundRocketMQListener(ProceedingJoinPoint joinPoint, BaseMessage message) throws Throwable {
        if (Boolean.FALSE.equals(duplicateSwitch)) {
            return joinPoint.proceed();
        }

        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof BaseMessage) {
            String messageId = message.getMessageId();

            if (duplicateMessageChecker.isDuplicate(messageId)) {
                log.warn("Duplicate message detected: {}", messageId);
                return null;
            }

            return joinPoint.proceed();
        }
        return joinPoint.proceed();
    }
}
