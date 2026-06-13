package com.naiterui.ehp.bs.doctor.annotation;

import java.lang.annotation.*;

/**
 * @author Administrator
 */
@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface ExcelPropertyCheck {
    // 为空校验
    boolean required() default false;

    //规则：字母+数字
    boolean checkRule() default false;

    String rule() default "^[A-Za-z0-9]+$";

    //纯数字
    boolean checkNumber() default false;

    //长度校验
    boolean checkLength() default false;

    int length() default -1;
    //最小值校验
    boolean checkMin() default false;

    //日期格式校验
    boolean checkDate() default false;

    //严格校验字符串精确匹配
    boolean checkEnum() default false;

    //重复校验
    boolean checkRepeat() default false;
}
