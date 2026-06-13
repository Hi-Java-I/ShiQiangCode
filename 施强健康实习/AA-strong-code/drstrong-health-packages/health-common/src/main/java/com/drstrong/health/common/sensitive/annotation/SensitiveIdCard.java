package com.drstrong.health.common.sensitive.annotation;

import com.drstrong.health.common.sensitive.strategy.SensitiveIdCardStrategy;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.*;

/**
 * 身份证号脱敏
 **/
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD})
@SensitiveInfo(strategy = SensitiveIdCardStrategy.class)
@JacksonAnnotationsInside
public @interface SensitiveIdCard {

}
