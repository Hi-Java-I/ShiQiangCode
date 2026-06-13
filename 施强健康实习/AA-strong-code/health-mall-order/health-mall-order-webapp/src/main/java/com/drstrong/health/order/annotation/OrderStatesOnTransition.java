package com.drstrong.health.order.annotation;

import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import org.springframework.statemachine.annotation.OnTransition;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @ClassName: OrdeerStatesOnTransition
 * @Author:fant
 * @Description: 订单状态改变注解
 * @Date:Create in 9:50 2022/8/31
 * @version: v2.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@OnTransition
public @interface OrderStatesOnTransition {

    OrderStatusEnum[] source() default {};

    OrderStatusEnum[] target() default {};
}
