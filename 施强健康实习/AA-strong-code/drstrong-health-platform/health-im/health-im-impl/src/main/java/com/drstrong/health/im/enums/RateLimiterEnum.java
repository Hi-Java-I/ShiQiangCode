package com.drstrong.health.im.enums;

/**
 * @author liping
 * @since 2022/9/5
 */
public enum RateLimiterEnum {

    SUCCESS,

    FAILED;

    public boolean isSuccess() {
        return this.equals(SUCCESS);
    }

    public boolean isFailed() {
        return this.equals(FAILED);
    }

}
