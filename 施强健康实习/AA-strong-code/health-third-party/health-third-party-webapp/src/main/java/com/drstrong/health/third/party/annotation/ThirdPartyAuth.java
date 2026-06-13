package com.drstrong.health.third.party.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ThirdPartyAuth {

    /** 是否校验时间戳（默认开启） */
    boolean checkTimestamp() default true;

    /** 是否校验Nonce唯一性（默认开启） */
    boolean checkNonce() default true;

    /** 允许的时间误差（秒） */
    long timeTolerance() default 300; // 5分钟

    /** 签名算法类型 */
    String algorithm() default "HMAC-SHA256";
}
