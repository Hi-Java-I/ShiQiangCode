package com.drstrong.health.common.sensitive.annotation;

import com.drstrong.health.common.sensitive.strategy.SensitiveNameStrategy;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.*;

/**
 * 姓名脱敏
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
@SensitiveInfo(strategy = SensitiveNameStrategy.class)
@JacksonAnnotationsInside
public @interface SensitiveName {

}
