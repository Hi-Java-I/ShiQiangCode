package com.drstrong.health.assistant.exception;

import com.drstrong.health.common.exception.DefaultExceptionAdvice;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
@Slf4j
public class DoctorAssistantExceptionHandler extends DefaultExceptionAdvice {

    @ExceptionHandler(value = DoctorAssistantException.class)
    @ResponseBody
    public <T> Result<T> handle(DoctorAssistantException exception) {
        log.error(exception.getMessage(), exception);
        return Result.failed(exception.getMessage());
    }

}
