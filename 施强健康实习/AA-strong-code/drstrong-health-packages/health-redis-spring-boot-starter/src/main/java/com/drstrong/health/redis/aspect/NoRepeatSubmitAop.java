package com.drstrong.health.redis.aspect;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.IPUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.redis.annotation.NoRepeatSubmit;
import com.drstrong.health.redis.utils.RedissLockUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.ObjectUtils;

import javax.validation.ValidationException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@Aspect
//@Component
@Slf4j
public class NoRepeatSubmitAop {

    @Around("execution(* *.*(..)) && @annotation(nrs)")
    public Object arround(ProceedingJoinPoint pjp, NoRepeatSubmit nrs) throws BusinessException {

        String prexfixKey = null;
        try {
            Long userId = UserUtil.getUserId();
            prexfixKey = String.valueOf(userId);
        } catch (Exception e) {
            prexfixKey = IPUtil.getIp(RequestContextHolderUtil.getRequest());
            prexfixKey = prexfixKey.replaceAll(":", "");
        }

        try {
            String noReSubmitKey = getNoReSubmitKey(pjp, nrs);
            String key = prexfixKey + ":" + noReSubmitKey;

            if (RedissLockUtil.tryLock(key, 0, nrs.expireSeconds())) {
                try {
                    return pjp.proceed();
                } finally {
                    RedissLockUtil.unlock(key);
                }
            } else {
                log.error("重复提交, key={}", key);
                throw new BusinessException(ResultStatus.REPEAT_ERROR);
            }
        } catch (ValidationException | BusinessException e) {
            throw e;
        } catch (Throwable throwable) {
            throwable.printStackTrace();
            throw new BusinessException(ResultStatus.ERROR);
        }
    }

    private String getNoReSubmitKey(ProceedingJoinPoint pjp, NoRepeatSubmit nrs) {
        // 获取参数对象列表
        Object[] args = pjp.getArgs();
        // 获取方法签名
        MethodSignature methodSignature = (MethodSignature) pjp.getSignature();
        // 得到方法
        Method method = methodSignature.getMethod();
        // 得到方法名
        String methodName = method.getName();
        // 获取参数数组
        Parameter[] parameters = method.getParameters();
        // 获取参数对象列表
        // 获取该注解属性值
        String prefix = nrs.prefix();
        if (ObjectUtils.isEmpty(prefix)) {
            prefix = pjp.getTarget().getClass().getName(); // 获取当前全路径类名
        }

        String[] keys = nrs.keys();
        if (keys.length == 1 && ObjectUtils.isEmpty(keys[0])) {
            return prefix + ":" + methodName;
        }

        // 初始化springEL表达式解析器实例
        ExpressionParser parser = new SpelExpressionParser();
        // 初始化解析内容上下文
        EvaluationContext context = new StandardEvaluationContext();
        // 把参数名和参数值放入解析内容上下文里
        for (int i = 0; i < parameters.length; i++) {
            if (args[i] != null) {
                // 添加解析对象目标
                context.setVariable(parameters[i].getName(), args[i]);
            }
        }
        // 解析定义key对应的值，拼接成key
        StringBuilder noReSubmitKey = new StringBuilder(prefix + ":" + methodName);
        for (String key : keys) {
            // 解析对象
            Expression expression = parser.parseExpression(key);
            noReSubmitKey.append("-").append(expression.getValue(context));
        }
        return noReSubmitKey.toString();
    }

}