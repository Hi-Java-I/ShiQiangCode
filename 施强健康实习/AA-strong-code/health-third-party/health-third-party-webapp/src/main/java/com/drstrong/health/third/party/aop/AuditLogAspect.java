package com.drstrong.health.third.party.aop;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.annotation.ThirdPartyAuth;
import com.drstrong.health.third.party.sign.entity.pgsql.ThirdPartyInterfaceCallRecordEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyInterfaceCallRecordService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import javax.annotation.Resource;
import javax.security.auth.message.AuthException;
import javax.servlet.http.HttpServletRequest;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Parameter;
import java.util.*;

@Aspect
@Component
@Slf4j
public class AuditLogAspect {

    @Resource
    private ThirdPartyInterfaceCallRecordService thirdPartyInterfaceCallRecordService;

    @Resource
    private HttpServletRequest request;

    @AfterReturning(value = "@annotation(authConfig)", returning = "result")
    public void logAccess(JoinPoint joinPoint, ThirdPartyAuth authConfig, Object result) {
        // 记录调用日志到数据库

        try {
            ThirdPartyInterfaceCallRecordEntity record = buildBaseRecord(joinPoint);

            // 设置响应数据（限制长度防止溢出）
            String responseJson = JSONUtil.toJsonStr(result);
            record.setResponseParam(responseJson.length() > 2000 ? responseJson.substring(0, 2000) : responseJson);

            // 请求状态
            record.setRequestState("SUCCESS");

            completeCommonFields(record);
            thirdPartyInterfaceCallRecordService.save(record);
        } catch (Exception e) {
            log.error("接口日志记录异常", e);
        }
    }

    // 异常通知
    @AfterThrowing(value = "@annotation(authConfig)", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, ThirdPartyAuth authConfig, Exception ex) {
        try {
            ThirdPartyInterfaceCallRecordEntity record = buildBaseRecord(joinPoint);

            // 异常信息处理
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String exceptionMsg = sw.toString();
            record.setExceptionDesc(exceptionMsg.length() > 2000 ? exceptionMsg.substring(0, 2000) : exceptionMsg);

            record.setRequestState("FAIL");

            completeCommonFields(record);
            thirdPartyInterfaceCallRecordService.save(record);
        } catch (Exception e) {
            log.error("异常日志记录异常", e);
        }
    }

    private ThirdPartyInterfaceCallRecordEntity buildBaseRecord(JoinPoint joinPoint) throws AuthException {
        ThirdPartyInterfaceCallRecordEntity record = new ThirdPartyInterfaceCallRecordEntity();

        // 请求头处理
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, String> headers = new HashMap<>();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            headers.put(name, request.getHeader(name));
        }
        record.setRequestHeaders(JSONUtil.toJsonStr(headers));

        // 获取第三方公钥
        record.setThirdPartyApiKey(request.getHeader("X-Api-Key"));

        // 请求路径和方法
        record.setRequestPath(request.getRequestURI());
        record.setHttpType(request.getMethod());

        // 请求参数处理
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            record.setRequestParam(request.getQueryString());
        } else {
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                    Parameter[] parameters = signature.getMethod().getParameters();
                    Object[] args = joinPoint.getArgs();
                    for (int i = 0; i < parameters.length; i++) {
                        if (parameters[i].isAnnotationPresent(RequestBody.class) && args[i] != null) {
                            Object arg = args[i];
                            String jsonValue = parseRequestBody(arg); // 统一解析方法
                            record.setRequestParam(StringUtils.abbreviate(jsonValue, 2000));
                            break;
                        }
                    }
                } catch (Exception e) {
                    throw new BusinessException("Error parsing request body");
                }
            }
        }

        return record;
    }

    /**
     * 统一处理请求体解析
     */
    private String parseRequestBody(Object arg) {
        if (arg instanceof String) {
            String strArg = (String) arg;
            // 判断是否为JSON数组
            if (strArg.trim().startsWith("[")) {
                JSONArray array = JSONArray.parseArray(strArg);
                return array.toJSONString();
            }
            return strArg;
        }

        // 处理数组/集合类型
        if (arg.getClass().isArray() || arg instanceof Collection) {
            JSONArray jsonArray = new JSONArray();
            Object[] items = (arg instanceof Collection) ?
                    ((Collection<?>) arg).toArray() : (Object[]) arg;
            for (Object item : items) {
                jsonArray.add(JSONObject.toJSON(item));
            }
            return jsonArray.toJSONString();
        }

        // 处理单个对象
        return JSONObject.toJSONString(arg);
    }

    private void completeCommonFields(ThirdPartyInterfaceCallRecordEntity record) {
        record.setDelFlag(0);
        record.setCreatedAt(new Date());
        record.setChangedAt(new Date());
    }
}
