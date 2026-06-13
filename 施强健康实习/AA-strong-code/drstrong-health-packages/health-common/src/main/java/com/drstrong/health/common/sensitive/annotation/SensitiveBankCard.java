package com.drstrong.health.common.sensitive.annotation;

import com.drstrong.health.common.sensitive.strategy.SensitiveBankCardStrategy;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.*;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/27 9:43
 */
@Documented
@Target({ ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@SensitiveInfo(strategy = SensitiveBankCardStrategy.class)
@JacksonAnnotationsInside
public @interface SensitiveBankCard {
}
