package com.drstrong.health.common.exception;

/**
 * @ClassName IdempotencyException
 * @Description 幂等性异常
 * @Author zhounan
 * @Date 2021/8/18 10:37
 * @Version v1.0
 */
public class IdempotencyException extends RuntimeException {
    private static final long serialVersionUID = -2012674672729989234L;

    public IdempotencyException(String message) {
        super(message);
    }
}
