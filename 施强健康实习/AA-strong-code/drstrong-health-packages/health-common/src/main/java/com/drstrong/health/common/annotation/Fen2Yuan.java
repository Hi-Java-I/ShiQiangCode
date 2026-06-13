package com.drstrong.health.common.annotation;

import com.drstrong.health.common.serializer.Fen2YuanFieldSerializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @description: 将分转换成元
 * @author: Mars
 * @date: 2021/9/9 7:50
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
@JacksonAnnotationsInside
@JsonSerialize(using = Fen2YuanFieldSerializer.class)
public @interface Fen2Yuan {

    String pattern() default "###,##0.00";

}
