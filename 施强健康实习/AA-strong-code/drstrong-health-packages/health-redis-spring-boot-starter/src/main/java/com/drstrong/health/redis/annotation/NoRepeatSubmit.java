package com.drstrong.health.redis.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD) // 作用到方法上
@Retention(RetentionPolicy.RUNTIME) // 运行时有效
/**
 * 功能描述 防止重复提交标记注解
 */
public @interface NoRepeatSubmit {
    /**
     * 限制接口再次提交时间（秒）
     */
    int expireSeconds() default 20;

    /**
     * 前缀属性，自定义防止redis的key重复
     */
    String prefix() default "";

    /**
     * 需要的参数名数组
     */
    String[] keys() default "";
}