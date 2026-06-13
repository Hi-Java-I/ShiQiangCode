package com.drstrong.health.datasync.annotation;

import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
@Repeatable(EhpJoins.class)
public @interface EhpJoin {

    String  value();
    Class<? extends Model<?>> clazz();
    String last() default "";
}
