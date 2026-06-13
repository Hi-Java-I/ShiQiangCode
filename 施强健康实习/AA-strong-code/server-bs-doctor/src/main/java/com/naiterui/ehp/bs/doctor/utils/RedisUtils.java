package com.naiterui.ehp.bs.doctor.utils;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.common.redis.RedisUtil;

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
    public static void set(String key, Object value, int timeout) {
        RedisUtil.valueOps().set(key, value, timeout);
    }

    // 添加数据至缓存(添加字符串类型缓存)
    public static void set(String key, String value) {
        RedisUtil.valueOps().set(key, value);
    }

    // 添加数据至缓存
    public static void set(String key, Object value) {
        RedisUtil.valueOps().set(key, value);
    }

    public static List<String> hmget(String key, String... fields) {
        return RedisUtil.hashOps().hmget(key, fields);
    }

    // 从缓存中获取数据
    public static Object get(String key) {
        return RedisUtil.valueOps().getObject(key);
    }

    public static String getString(String key) {
        return RedisUtil.valueOps().getString(key);
    }

    // 从缓存中获取数据
    public static Map<String, Object> mGet(List<String> keys) {
        Map<String, Object> map = new HashMap<>();
        for (String k : keys) {
            map.put(k, get(k));
        }
        return map;
    }

    // 从缓存中删除指定数据
    public static void delete(String key) {
        RedisUtil.keyOps().delete(key);
    }

    // 从缓存中批量删除
    public static void delete(Collection<String> keys) {
        if (null == keys || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            RedisUtil.keyOps().delete(key);
        }
    }

    // 判断缓存中是否存在指定的KEY
    public static boolean existsKey(String key) {
        return RedisUtil.keyOps().existsKey(key);
    }

    // 自增方法
    public static long incre(String key) {
        return RedisUtil.keyOps().incr(key);
    }

    // 获取指定通配符key集合
    public static Set<String> fuzzyKey(String pattern) {
        return RedisUtil.keyOps().fuzzyKey(pattern);
    }

    // 取出整个map
    public static Map<String, String> hgetAll(String key) {
        return RedisUtil.hashOps().hgetAll(key);
    }

    public static void hmset(String key, Map<String, String> hash) {
        RedisUtil.hashOps().hmset(key, hash);
    }

    // 获取map中的entry
    public static String hget(String key, String field) {
        return RedisUtil.hashOps().hget(key, field);
    }

    // 设置map中key,value
    public static void hset(String key, String field, String value) {
        RedisUtil.hashOps().hset(key, field, value);
    }

    // 删除map中
    public static void hdel(String key, String... fields) {
        RedisUtil.hashOps().hdel(key, fields);
    }

    // rpush
    public static void rpush(String key, String signDetailId) {
        RedisUtil.listOps().rpush(key, signDetailId);
    }

    // lpush
    public static void lpush(String key, String value) {
        RedisUtil.listOps().lpush(key, value);
    }

    // lrange
    public static List<String> lrange(String key, long start, long end) {
        return RedisUtil.listOps().lrange(key, start, end);
    }

    // sismember
    public static boolean sismember(String key, String member) {
        return RedisUtil.setOps().sismember(key, member);
    }

    // smember
    public static Set<String> smember(String key) {
        return RedisUtil.setOps().smembers(key);
    }

    // sadd
    public static void sadd(String key, String... members) {
        RedisUtil.setOps().sadd(key, members);
    }

    // srem
    public static void srem(String key, String... members) {
        RedisUtil.setOps().srem(key, members);
    }

    // 向有序集合添加一个或多个成员，或者更新已存在成员的分数
    public static Long zadd(String key, double score, String member) {
        return RedisUtil.zsetOps().zadd(key, score, member);
    }

    /**
     * 有序结合添加或更新多个成员及score
     * RedisUtils.zadd()
     *
     * @param key
     * @param scoreMembers
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年6月20日
     * @since 2.8.0
     */
    public static Long zadd(String key, Map<String, Double> scoreMembers) {
        return RedisUtil.zsetOps().zadd(key, scoreMembers);
    }

    // 通过分数返回有序集合指定区间内的成员
    public static Set<String> zrangeByScore(String key, double min, double max) {
        return RedisUtil.zsetOps().zrangeByScore(key, min, max);
    }


    // 返回有序集中，成员的分数值
    public static Double zscore(String key, String member) {
        return RedisUtil.zsetOps().zscore(key, member);
    }

    // 有序集合中对指定成员的分数加上增量 score
    public static Double zincrby(String key, double score, String member) {
        return RedisUtil.zsetOps().zincrby(key, score, member);
    }

    // 移除有序集中的一个或多个成员，不存在的成员将被忽略
    public static Long zrem(String key, String... members) {
        return RedisUtil.zsetOps().zrem(key, members);
    }

    // 移除有序集合中给定的分数区间的所有成员
    public static Long zremrangeByScore(String key, double start, double end) {
        return RedisUtil.zsetOps().zremrangeByScore(key, start, end);
    }

    // llen
    public static Long llen(String key) {
        return RedisUtil.listOps().llen(key);
    }

    // lpop
    public static String lpop(String key) {
        return RedisUtil.listOps().lpop(key);
    }

    // expire
    public static Long expire(String key, int seconds) {
        return RedisUtil.keyOps().expire(key, seconds);
    }

}
