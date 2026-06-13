package com.drstrong.health.common.utils;


import com.drstrong.health.common.exception.BusinessException;

/**
 * 断言
 * ruichen
 */
public class AssertUtils {

    /**
     * 条件真假判断，假抛出异常
     *
     * @param expression 判断条件
     * @param message    错误提示信息
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression)
            throw new BusinessException(message);
    }

    public static void isTrue(boolean expression, String code, String message) {
        if (!expression)
            throw new BusinessException(code, message);
    }

    /**
     * 条件真假判断，真抛出异常
     *
     * @param expression 判断条件
     * @param message    错误提示信息
     */
    public static void notTrue(boolean expression, String message) {
        if (expression)
            throw new BusinessException(message);
    }

    public static void notTrue(boolean expression, String code, String message) {
        if (expression)
            throw new BusinessException(code, message);
    }

    /**
     * 条件空判断，错误抛出异常
     *
     * @param object  判断对象
     * @param message 错误提示信息
     */
    public static void notNull(Object object, String message) {
        if (object == null)
            throw new BusinessException(message);
    }

    public static void notNull(Object object, String code, String message) {
        if (object == null)
            throw new BusinessException(code, message);
    }

    /**
     * 条件空判断，错误抛出异常
     *
     * @param object  判断对象
     * @param message 错误提示信息
     */
    public static void isNull(Object object, String message) {
        if (object != null)
            throw new BusinessException(message);
    }

    public static void isNull(Object object, String code, String message) {
        if (object != null)
            throw new BusinessException(code, message);
    }
}
