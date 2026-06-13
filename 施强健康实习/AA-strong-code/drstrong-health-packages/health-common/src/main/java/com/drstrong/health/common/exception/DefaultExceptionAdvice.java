package com.drstrong.health.common.exception;

import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


/**
 * @ClassName DefaultExceptionAdvice
 * @Description 默认异常处理
 * @Author nodream007
 * @Date 2021/8/18 10:25
 * @Version v1.0
 */
@RestControllerAdvice
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DefaultExceptionAdvice {
    /**
     * IllegalArgumentException异常处理返回json
     * 返回状态码:400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({IllegalArgumentException.class})
    public <T> Result<T> badRequestException(IllegalArgumentException e) {
        return defHandler("参数解析失败", e);
    }

    /**
     * AccessDeniedException异常处理返回json
     * 返回状态码:403
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({AccessDeniedException.class})
    public <T> Result<T> badMethodExpressException(AccessDeniedException e) {
        return defHandler("没有权限请求当前方法", e);
    }

    /**
     * 返回状态码:405
     */
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler({HttpRequestMethodNotSupportedException.class})
    public <T> Result<T> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return defHandler("不支持当前请求方法", e);
    }

    /**
     * 返回状态码:415
     */
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ExceptionHandler({HttpMediaTypeNotSupportedException.class})
    public <T> Result<T> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        return defHandler("不支持当前媒体类型", e);
    }

    /**
     * SQLException sql异常处理
     * 返回状态码:500
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler({SQLException.class})
    public <T> Result<T> handleSQLException(SQLException e) {
        return defHandler("服务运行SQLException异常", e);
    }

    /**
     * IdempotencyException 幂等性异常
     * 返回状态码:200
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(IdempotencyException.class)
    public <T> Result<T> handleException(IdempotencyException e) {
        return Result.failed(e.getMessage());
    }


    @ExceptionHandler(BusinessException.class)
    public <T> Result<T> handBusinessException(BusinessException be) {
        log.warn("业务异常: {}",be.getMessage(), be);
        return Result.failed(be);
    }

    @ExceptionHandler(ValidationException.class)
    public <T> Result<T> handValidationException(ValidationException ve) {
        return defHandler(ResultStatus.PARAM_ERROR, ve);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handMethodArgumentNotValidException(MethodArgumentNotValidException me) {
        log.error("数据校验出现问题：{}，异常类型：{}", me.getMessage(), me.getClass());

        BindingResult bindingResult = me.getBindingResult();
        Map<String, String> errMap = Maps.newHashMap();
        bindingResult.getFieldErrors().forEach(fieldError -> errMap.put(fieldError.getField(), fieldError.getDefaultMessage()));

        log.error("参数错误详情：{}, 错误数：{}", errMap, bindingResult.getFieldErrorCount()); // 后端开发通过日志排查

        Set<String> errorSet = new HashSet<>(errMap.values());
        // 返回给前端页面去重后的所有错误信息
        return Result.of(null, ResultStatus.PARAM_ERROR.getCode(), String.join("\n", errorSet), false);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<String> handMissingServletRequestParameterException(MissingServletRequestParameterException me) {
        return defHandler(ResultStatus.PARAM_ERROR, me);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<String> handConstraintViolationException(ConstraintViolationException e) {
        log.warn("违反约束条件：{}，异常类型：{}", e.getMessage(), e.getClass());

        Set<ConstraintViolation<?>> constraintViolations = e.getConstraintViolations();

        Map<String, String> errMap = Maps.newHashMap();
        for (ConstraintViolation<?> constraintViolation : constraintViolations) {
            errMap.put(constraintViolation.getPropertyPath().toString(), constraintViolation.getMessage());
        }

        log.error("参数错误详情：{}, 错误数：{}", errMap, constraintViolations.size()); // 后端开发通过日志排查

        Set<String> errorSet = new HashSet<>(errMap.values());
        // 返回给前端页面去重后的所有错误信息
        return Result.of(null, ResultStatus.PARAM_ERROR.getCode(), String.join("\n", errorSet), false);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public <T> Result<T> handNoFoundException(NoHandlerFoundException e) {
        return defHandler(ResultStatus.NOT_FOUND, e);
    }

    /**
     * 所有异常统一处理
     * 返回状态码:500
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public <T> Result<T> handleException(Exception e) {
        return defHandler("未知异常", e);
    }

    private <T> Result<T> defHandler(String msg, Exception e) {
        log.error(msg, e);
        return Result.failed(msg);
    }

    private <T> Result<T> defHandler(IBaseResult result, Exception e) {
        log.error(result.getMessage(), e);
        return Result.failed(result);
    }
}
