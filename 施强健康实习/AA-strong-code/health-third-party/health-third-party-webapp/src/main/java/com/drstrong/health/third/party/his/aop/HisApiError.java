package com.drstrong.health.third.party.his.aop;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * HIS 调用异常返回值的处理注解
 *
 * @author liuqiuyi
 * @date 2023/4/11 16:29
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface HisApiError {

}
