package com.drstrong.health.order.controller.exception;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.model.response.result.ResultStatus;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.HandlerMethod;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 全局异常捕获
 */
@ControllerAdvice
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Result globalExceptionHandle(Exception e, HandlerMethod handlerMethod) {
        Result result = Result.failed("");
        log.error("发生错误=============={}", handlerMethod.getMethod().getName(), e);
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException argException = (MethodArgumentNotValidException) e;
            List<ArgumentInvalidResult> invalidArguments = Lists.newArrayList();
            for (FieldError error : argException.getBindingResult().getFieldErrors()) {
                ArgumentInvalidResult argResult = ArgumentInvalidResult.builder().defaultMessage(error.getDefaultMessage()).field(error.getField()).rejectedValue(error.getRejectedValue()).build();
                invalidArguments.add(argResult);
            }
            // 获取具体错误信息
            String errorMessageStr = invalidArguments.stream().map(ArgumentInvalidResult::getDefaultMessage).collect(Collectors.joining("!"));
            result.code(String.valueOf(HttpStatus.BAD_REQUEST.value()));
            result.message(errorMessageStr);
        } else if (e instanceof BusinessException) {
            result.code(((BusinessException) e).getCode());
            result.message(e.getMessage());
        } else {
            result.message(e.getMessage());
        }
        return result;
    }


    /**
     * 参数校验异常
     *
     * @param exception 请求对象
     * @return 响应体
     */
    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseBody
    public Result handleValidException(MethodArgumentNotValidException exception) {
        BindingResult result = exception.getBindingResult();
        StringBuilder errorMsg = new StringBuilder();
        if (result.hasErrors()) {
            List<FieldError> fieldErrors = result.getFieldErrors();
            fieldErrors.forEach(error -> {
                log.error("valid result field:{},msg:{}", error.getField(), error.getDefaultMessage());
                errorMsg.append(error.getDefaultMessage()).append("!");
            });
        }
        exception.printStackTrace();
        return Result.failed(null, errorMsg.toString());
    }


    @ExceptionHandler({ConstraintViolationException.class})
    @ResponseBody
    public Result<String> handConstraintViolationException(ConstraintViolationException e) {
        log.warn("违反约束条件：{}，异常类型：{}", e.getMessage(), e.getClass());
        Set<ConstraintViolation<?>> constraintViolations = e.getConstraintViolations();
        Map<String, String> errMap = Maps.newHashMap();
        Iterator var4 = constraintViolations.iterator();

        while (var4.hasNext()) {
            ConstraintViolation<?> constraintViolation = (ConstraintViolation) var4.next();
            errMap.put(constraintViolation.getPropertyPath().toString(), constraintViolation.getMessage());
        }

        log.error("参数错误详情：{}, 错误数：{}", errMap, constraintViolations.size());
        Set<String> errorSet = new HashSet<>(errMap.values());
        return Result.of(null, ResultStatus.PARAM_ERROR.getCode(), String.join("\n", errorSet), false);
    }
}
