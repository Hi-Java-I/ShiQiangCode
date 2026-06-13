package com.drstrong.health.log.aspect;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.ExceptionUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.sleuth.constants.SleuthConstant;
import com.google.common.collect.Maps;
import com.yomahub.tlog.constant.TLogConstants;
import com.yomahub.tlog.context.TLogContext;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.ThreadContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 实现Controller层的日志切面
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 900)
@Aspect
//@Component 不需要次注解，已经在spring.factories中配置过了
@ConditionalOnProperty(value = "healthlog.request.enable", matchIfMissing = true)
@Slf4j
public class ControllerLogAspect {

    /**
     * 是否输出返回结果
     */
    @Value("${healthlog.request.result.print:false}")
    private boolean isPrint;

    /**
     * 是否打印日志
     */
    @Value("${healthlog.request.enable:true}")
    private boolean enable;

    /**
     * 返回结果默认限制500个字符，如果小于等于0，则不限制
     */
    @Value("${healthlog.request.result.limit:5000}")
    private int limit;

    @Value("${healthlog.request.params.limit:5000}")
    private int requestParamsLimit;

    private static final String TIME_COST = "timeCost";

    public ControllerLogAspect(){
        log.info("ControllerLogAspect init ");
    }

    /**
     * 定义一个切入点
     */
    @Pointcut("@within(org.springframework.stereotype.Controller) || @within(org.springframework.web.bind.annotation.RestController)")
    public void weblogPointcut() {
    }

    @Around("weblogPointcut()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {

        Object result = null;
        if(enable) {
            long start = System.currentTimeMillis();
            try {
                result = proceedingJoinPoint.proceed();
                processNormalRequest(proceedingJoinPoint, result, start);
            } catch (Throwable e) {
                processErrorRequest(proceedingJoinPoint, start, e);

                throw e;
            }
        }else{
            result = proceedingJoinPoint.proceed();
        }

        return result;
    }

    private void processErrorRequest(ProceedingJoinPoint proceedingJoinPoint, long start, Throwable e) {
        Consumer action = (t)->  printErrorRequestLog(proceedingJoinPoint, e);
        printRequestLog(start, action);
    }

    private void processNormalRequest(ProceedingJoinPoint proceedingJoinPoint, Object result, long start) {
        Consumer action = (t)-> printNormalRequestLog(proceedingJoinPoint, result);
        printRequestLog(start,action);
    }

    private void printRequestLog(long start, Consumer action) {
        try {
            ThreadContext.put(TIME_COST, String.valueOf(System.currentTimeMillis() - start) );
            HttpServletRequest request = RequestContextHolderUtil.getRequest();
            if (request != null) {
                ThreadContext.put(SleuthConstant.CALL_CHAIN, request.getHeader(SleuthConstant.CALL_CHAIN));
                ThreadContext.put(SleuthConstant.REQUEST_ID, request.getHeader(SleuthConstant.REQUEST_ID));
                ThreadContext.put(TLogConstants.TLOG_TRACE_KEY, TLogContext.getTraceId());
            }
            action.accept(null);
        } catch (Exception ex) {
            log.error("日志切面异常，e={}", ExceptionUtil.getStackTrace(ex));
        } finally {
            ThreadContext.remove(TIME_COST);
            ThreadContext.remove(SleuthConstant.CALL_CHAIN);
            ThreadContext.remove(SleuthConstant.REQUEST_ID);
            ThreadContext.remove(TLogConstants.TLOG_TRACE_KEY);
        }
    }



    private void printNormalRequestLog(ProceedingJoinPoint proceedingJoinPoint, Object result) {
        HttpServletRequest request = RequestContextHolderUtil.getRequest();
        if (Objects.isNull(request)) {
            log.info("远程调用方法{}正常结束, args: {}", proceedingJoinPoint.getSignature().getName(), proceedingJoinPoint.getArgs());
            return;
        }
        RequestInfo requestInfo = new RequestInfo();
        requestInfo.setUrl(request.getRequestURL().toString());

        requestInfo.setHttpMethod(request.getMethod());
        requestInfo.setClassMethod(String.format("%s.%s", proceedingJoinPoint.getSignature().getDeclaringTypeName(),
                proceedingJoinPoint.getSignature().getName()));
        requestInfo.setRequestParams(getRequestParamsByJoinPoint(proceedingJoinPoint));
        requestInfo.setRequestHeaders(getRequestHeaders());
        if (isPrint) {
            requestInfo.setResult(truncatedResult(result, limit));
        }
        log.info(JSON.toJSONString(requestInfo));
    }

    private Object truncatedResult(Object result, int limit) {
        if (limit > 0 && Objects.nonNull(result)) {
            String resultStr = String.valueOf(result);
            if (resultStr.length() > limit) {
                result = resultStr.substring(0, limit);
            }
        }
        return result;
    }

    private void printErrorRequestLog(JoinPoint joinPoint, Throwable e) {
        HttpServletRequest request = RequestContextHolderUtil.getRequest();
        if (Objects.isNull(request)) {
            log.error("远程调用方法{}异常结束, args: {}", joinPoint.getSignature().getName(), joinPoint.getArgs());
            return;
        }
        RequestErrorInfo requestErrorInfo = new RequestErrorInfo();
        requestErrorInfo.setUrl(request.getRequestURL().toString());
        requestErrorInfo.setHttpMethod(request.getMethod());
        requestErrorInfo.setClassMethod(String.format("%s.%s", joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName()));
        requestErrorInfo.setRequestParams(getRequestParamsByJoinPoint(joinPoint));
        requestErrorInfo.setRequestHeaders(getRequestHeaders());
        requestErrorInfo.setError(Objects.isNull(e.getMessage()) ? ExceptionUtil.getStackTrace(e) : e.getMessage());

        if (e instanceof BusinessException) {
            log.warn(JSON.toJSONString(requestErrorInfo));
        } else {
            log.error(JSON.toJSONString(requestErrorInfo));
        }
    }

    /**
     * 获取入参
     */
    private Map<String, Object> getRequestParamsByJoinPoint(JoinPoint joinPoint) {
        //参数名
        String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
        //参数值
        Object[] paramValues = joinPoint.getArgs();

        try {
            return buildRequestParam(paramNames, paramValues);
        } catch (Exception e) {
            log.error("日志切面获取入参报错，e={}", ExceptionUtil.getStackTrace(e));
            return null;
        }
    }

    private Map<String, Object> getRequestHeaders() {
        HttpServletRequest request = RequestContextHolderUtil.getRequest();
        if (Objects.nonNull(request)) {
            Map<String, Object> requestHeaders = new HashMap();
            requestHeaders.put(GlobalConstant.USER_ID_HEADER, request.getHeader(GlobalConstant.USER_ID_HEADER));
            requestHeaders.put(GlobalConstant.TOKEN_HEADER, request.getHeader(GlobalConstant.TOKEN_HEADER));
            return requestHeaders;
        }
        return null;
    }

    private Map<String, Object> buildRequestParam(String[] paramNames, Object[] paramValues) {
        Map<String, Object> requestParams = Maps.newHashMap();
        for (int i = 0; i < paramNames.length; i++) {
            Object value = paramValues[i];

            // 如果是文件对象
            if (value instanceof MultipartFile) {
                MultipartFile file = (MultipartFile) value;
                value = file.getOriginalFilename();  // 获取文件名
            } else if (value instanceof MultipartFile[]) {
                MultipartFile[] files = (MultipartFile[]) value;
                value = streamOf(files).map(MultipartFile::getOriginalFilename).collect(Collectors.toList());
            } else if (value instanceof HttpServletRequest || value instanceof HttpServletResponse) {
                continue;
            }

            // 限制参数长度
            if (requestParamsLimit > 0) {
                String valueStr = JSON.toJSONString(value);
                if (valueStr.length() > requestParamsLimit) {
                    value = valueStr.substring(0, requestParamsLimit);
                }
            }

            requestParams.put(paramNames[i], value);
        }

        return requestParams;
    }

    public static <T> Stream<T> streamOf(T[] array) {
        return ArrayUtils.isEmpty(array) ? Stream.empty() : Arrays.stream(array);
    }

    @Data
    public static class RequestInfo {
        private String requestId;
        private String callChain;
        private String traceId;
        private String url;
        private String httpMethod;
        private String classMethod;
        private Object requestParams;
        private Object requestHeaders;
        private Object result;

        public RequestInfo(){
            HttpServletRequest request = RequestContextHolderUtil.getRequest();
            if (request != null) {
                this.callChain = request.getHeader(SleuthConstant.CALL_CHAIN);
                this.requestId = request.getHeader(SleuthConstant.REQUEST_ID);
                this.traceId = TLogContext.getTraceId();
            }
        }
    }

    @Data
    public static class RequestErrorInfo extends  RequestInfo{
        private String error;
    }

}
