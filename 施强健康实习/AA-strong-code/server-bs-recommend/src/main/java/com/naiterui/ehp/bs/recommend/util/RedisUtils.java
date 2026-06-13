package com.naiterui.ehp.bs.recommend.util;

import com.naiterui.common.redis.RedisUtil;

import java.util.List;

/**
 * Redis工具类封装
 * <p>
 * File name : RedisUtils.java
 * </P>
 * <p>
 * Author : zhouyanxin
 * </P>
 * <p>
 * Date : 2015年7月2日
 * </P>
 */
public final class RedisUtils {


    // 添加数据至缓存
    public static void set(final String key, final Object value, final int timeout) {
        RedisUtil.valueOps().set(key, value, timeout);
    }

    // 添加数据至缓存(添加字符串类型缓存)
    public static void set(final String key, final String value) {
        RedisUtil.valueOps().set(key, value);
    }

    // 添加数据至缓存
    public static void set(final String key, final Object value) {
        RedisUtil.valueOps().set(key, value);
    }

    public static List<String> hmget(String key, String... fields) {
        return RedisUtil.hashOps().hmget(key, fields);
    }

    // 从缓存中获取数据
    public static Object get(final String key) {
        return RedisUtil.valueOps().getObject(key);
    }

    public static String getString(final String key) {
        return RedisUtil.valueOps().getString(key);
    }


    // 从缓存中删除指定数据
    public static void delete(final String key) {
        RedisUtil.keyOps().delete(key);
    }

    // 自增方法
    public static long incre(final String key) {
        return RedisUtil.keyOps().incr(key);
    }

    public static Long incr(final String key) {
        return RedisUtil.keyOps().incr(key);
    }

    public static Long decr(final String key) {
        return RedisUtil.keyOps().decr(key);
    }

    // 获取map中的entry
    public static String hget(String key, String field) {
        return RedisUtil.hashOps().hget(key, field);
    }

    // existsKey
    public static boolean existsKey(String key) {
        return RedisUtil.keyOps().existsKey(key);
    }

    // opsExpire
    public static void opsExpire(String key, int seconds) {
        RedisUtil.keyOps().expire(key, seconds);
    }
}
