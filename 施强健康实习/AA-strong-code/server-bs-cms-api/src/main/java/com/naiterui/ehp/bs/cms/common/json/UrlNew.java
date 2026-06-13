package com.naiterui.ehp.bs.cms.common.json;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.METHOD })
@JacksonAnnotationsInside
@JsonSerialize(using = UrlNewFieldSerializer.class)
@JsonDeserialize(using = UrlNewFieldDeserialize.class)
public @interface UrlNew {
    /**
     * 如果设置host，那么不会获取config
     */
    String host() default "";


    /**
     * 从数据库字段获取 "db" , 从配置文件获取 "config"
     */
    String type() default "db";

    /**
     * 读取配置
     */
    String config();

    String code();
}
