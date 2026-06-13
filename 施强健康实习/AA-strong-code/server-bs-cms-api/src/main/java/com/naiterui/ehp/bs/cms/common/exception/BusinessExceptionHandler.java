package com.naiterui.ehp.bs.cms.common.exception;

import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.util.StreamUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.security.exception.AuthenticationException;

import lombok.extern.slf4j.Slf4j;


/**
 * 异常处理器
 */
@Slf4j
@RestControllerAdvice
public class BusinessExceptionHandler {

    /**
     * 处理自定义异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity handleException(BusinessException e) {
        return ResponseEntity.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity handleDuplicateKeyException(DuplicateKeyException e) {
        return ResponseEntity.error("数据库中已存在该记录");
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity handleDisabledException(DisabledException e) {
        return ResponseEntity.error("账户被禁用，请联系管理员!");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity handleAuthenticationException(AuthenticationException e) {
        return ResponseEntity.error(e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity handleAuthorizationException(AccessDeniedException e) {
        return ResponseEntity.error("没有权限，请联系管理员授权!");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity handleException(Exception e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.error(e.getMessage());
    }

    @ExceptionHandler(UndeclaredThrowableException.class)
    public ResponseEntity handleUndeclaredThrowableException(UndeclaredThrowableException e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.error(e.getUndeclaredThrowable().getMessage());
    }

    /**
     * 参数异常
     */
    @ResponseBody
    @ResponseStatus(value = HttpStatus.OK)
    @ExceptionHandler(value = {ConstraintViolationException.class})
    public ResponseEntity handlerValidationException(ConstraintViolationException e, HttpServletRequest request) {
        Set<ConstraintViolation<?>> constraintViolations = e.getConstraintViolations();
        List<String> collect = constraintViolations.stream()
                                                   .map(ConstraintViolation::getMessage)
                                                   .collect(Collectors.toList());
        List<String> stringList = constraintViolations.stream()
                                                      .map(constraintViolation -> "【字段:" + constraintViolation.getPropertyPath() + " 值:" + constraintViolation
                                                              .getInvalidValue() + " 错误信息:" + constraintViolation
                                                              .getMessage() + "】").collect(Collectors.toList());
        log.warn("请求参数异常 请求数据：{} {}", this.getParamsStr(request), Joiner.on(",").join(stringList));
        return ResponseEntity.error(Joiner.on(",").join(collect));
    }


    /**
     * 参数异常
     */
    @ResponseBody
    @ResponseStatus(value = HttpStatus.OK)
    @ExceptionHandler(value = {IllegalStateException.class})
    public ResponseEntity handlerIllegalStateException(IllegalStateException e, HttpServletRequest request) {
        log.warn("请求参数异常 {} {}", e.getLocalizedMessage(), this.getParamsStr(request), e);
        return ResponseEntity.error("请求参数异常");
    }

    @ResponseBody
    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseStatus(value = HttpStatus.OK)
    public ResponseEntity requestTypeMismatch(MethodArgumentNotValidException e, HttpServletRequest request) {
        List<FieldError> bindingResult = this.getBindingResult(e.getBindingResult(), request);
        List<String> collect = bindingResult.stream().map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.toList());
        return ResponseEntity.error(Joiner.on(",").join(collect));
    }


    /**
     * 参数异常
     */
    @ResponseBody
    @ResponseStatus(value = HttpStatus.OK)
    @ExceptionHandler(value = {BindException.class})
    public ResponseEntity handlerBindException(BindException e, HttpServletRequest request) {
        List<FieldError> bindingResult = this.getBindingResult(e.getBindingResult(), request);
        List<String> collect = bindingResult.stream().map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.toList());
        return ResponseEntity.error(Joiner.on(",").join(collect));
    }

    private List<FieldError> getBindingResult(BindingResult bindingResult, HttpServletRequest request) {
        List<FieldError> collect = bindingResult.getAllErrors()
                                                .stream()
                                                .filter(allError -> allError instanceof FieldError)
                                                .map(allError -> (FieldError) allError)
                                                .collect(Collectors.toList());
        List<String> stringList = collect.stream()
                                         .map(fieldError -> "【字段:" + fieldError.getField() + " 值:" + fieldError.getRejectedValue() + " 错误信息:" + fieldError
                                                 .getDefaultMessage() + "】")
                                         .collect(Collectors.toList());
        log.error("请求参数异常，请求地址：{} {}", request.getRequestURI(), Joiner.on(",").join(stringList));
        return collect;

    }

    @SuppressWarnings("WeakerAccess")
    protected String getParamsStr(HttpServletRequest request) {

        //请求方式
        String method = request.getMethod();

        //请求URL
        String url = request.getRequestURL().toString();

        //header请求参数
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, List<String>> headerMaps = this.getParameter(request, headerNames);

        //请求参数
        Enumeration<String> parameterNames = request.getParameterNames();
        Map<String, List<String>> parameterMaps = this.getParameter(request, parameterNames);

        String body = null;
        try (ServletInputStream inputStream = request.getInputStream()) {
            //如果使用了@RequestBody，那么这里的流其实已经关闭了，在读取就会报错了！！！！
            if (!inputStream.isFinished()) {
                body = StreamUtils.copyToString(inputStream, Charsets.UTF_8);
            }
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }

        return Joiner.on(" , ").skipNulls()
                     .join(new String[]{String.format("url：%s , method：%s", url, method),
                             headerMaps.isEmpty() ? null : String.format("header：%s", headerMaps),
                             parameterMaps.isEmpty() ? null : String.format("parameter：%s", parameterMaps),
                             StringUtils.isEmpty(body) ? null : String.format("body：%s", body),
                     });
    }

    /**
     * 获取请求参数
     *
     * @param request
     * @param parameterNames
     *
     * @return
     */
    private Map<String, List<String>> getParameter(HttpServletRequest request, Enumeration<String> parameterNames) {
        Map<String, List<String>> parameterMaps = new HashMap<>();
        while (parameterNames.hasMoreElements()) {
            String paramName = parameterNames.nextElement();
            String[] parameterValues = request.getParameterValues(paramName);
            if (parameterValues != null && parameterValues.length > 0) {
                parameterMaps.put(paramName, Arrays.asList(parameterValues));
            }
        }
        return parameterMaps;
    }

}
