package com.drstrong.health.third.party.route.parse.annotation;

import java.lang.annotation.*;

/**
 * @description 回调路由注解
 * @author qiaojie
 **/
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Route {

    String callbackType();
}
