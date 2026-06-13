package com.naiterui.ehp.bs.recommend.exception;

import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static com.naiterui.ehp.bs.recommend.exception.CureRecommendRuntimeException.NEED_NEW_CURE_CODE;

@ControllerAdvice
public class CureRecommendExceptionHandler {


    @ExceptionHandler(CureRecommendRuntimeException.class)
    public ResponseEntity<ResponseVO<?>> handleCustomRuntimeException(CureRecommendRuntimeException ex) {
        // 构造自定义异常的响应对象
        ResponseVO<?> response = new ResponseVO<>(NEED_NEW_CURE_CODE, ex.getMessage(), null);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}