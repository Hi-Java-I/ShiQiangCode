package com.naiterui.ehp.bs.recommend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.OK)
public class CureRecommendRuntimeException extends RuntimeException {
    public static final String NEED_NEW_CURE = "当前问诊已结束，需要先发起问诊";

    public static final int NEED_NEW_CURE_CODE = 10086;
    public CureRecommendRuntimeException(String message) {
        super(message);
    }
}