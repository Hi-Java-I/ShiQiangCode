package com.drstrong.health.common.sensitive.annotation;

import com.drstrong.health.common.sensitive.strategy.SensitiveMobileStrategy;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.*;

/**
 * 手机号脱敏
 * @author yhq
 * @date 2021年9月7日 08点51分
 **/
@Documented
@Target({ ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@SensitiveInfo(strategy = SensitiveMobileStrategy.class)
@JacksonAnnotationsInside
public @interface SensitiveMobile {

}
