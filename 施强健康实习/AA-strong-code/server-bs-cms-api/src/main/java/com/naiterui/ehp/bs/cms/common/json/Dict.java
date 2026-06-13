package com.naiterui.ehp.bs.cms.common.json;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
@JacksonAnnotationsInside
@JsonSerialize(using = DictFieldSerializer.class)
public @interface Dict {

    /**
     * 字典来源，需要指定枚举
     */
    Class<? extends BaseDict>[] source() default {};

    /**
     * 字典类型
     */
    String type();

}
