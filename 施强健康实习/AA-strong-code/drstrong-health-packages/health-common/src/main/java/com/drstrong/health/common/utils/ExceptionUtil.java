package com.drstrong.health.common.utils;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import org.slf4j.Logger;

import javax.validation.ValidationException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * @description: 异常工具类（输出异常日志）
 * @author: Mars
 * @date: 2021/9/8 16:40
 */
public class ExceptionUtil {
    private ExceptionUtil() {
    }

    public static <T> Result<T> get(Exception e, Logger log) {
        return get(e, log, null);
    }


    public static <T> Result<T> get(Exception e, Logger log, Object... param) {
        if (e instanceof BusinessException) {
            if (log != null) {
                log.warn("------warn:{}", e.getMessage());
            }
            throw (BusinessException) e;
        } else if (e instanceof ValidationException) {
            throw (ValidationException) e;
        }
        if (log != null) {
            log.error("------error:{}, param:{}", getStackTrace(e), param);
        }
        throw new BusinessException(ResultStatus.ERROR);
    }


    public static String getStackTrace(Throwable e) {
        try (StringWriter sw = new StringWriter(); PrintWriter pw = new PrintWriter(sw)) {
            e.printStackTrace(pw);
            pw.flush();
            sw.flush();
            return sw.toString();
        } catch (IOException ex) {
            return ex.getMessage();
        }
    }
}
