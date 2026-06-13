package com.naiterui.ehp.bs.cms.common.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
/**
 * redis keys 操作类
 *
 * @author liuqiuyi
 * @date 2025/7/28 20:01
 */
@Slf4j
@Component
public class RedisKeysUtils {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void deleteKey(String key) {
        if (StrUtil.isEmpty(key)) {
            log.info("key 为空,不处理");
            return;
        }
        List<String> scanKeys = scanKeys("*" + key + "*", 500);
        if (CollectionUtil.isEmpty(scanKeys)) {
            return;
        }
        redisTemplate.delete(scanKeys);
        log.info("删除 {} 个key, 删除的key为: {}", scanKeys.size(), scanKeys);
    }

    /**
     * 异步删除指定的 key 集合,考虑到 scan 命令比较耗时,采用异步的方式删除,避免影响主流程
     * <p/>存在两个问题:
     *  1. keys size 不要太大,否则会占用大量线程,目前只会有几个key且触发删除的频率不大,暂不考虑使用指定的线程池
     *  2. 如果删除前 key 有变动,删除后重新从数据库中加载,影响不大; 如果数据库操作成功,异步操作删除key失败,会存在脏数据的可能,老写法中也可能存在这种问题,且都是 cms 用户权限等问题,影响面不大,暂不考虑
     *
     * @author liuqiuyi
     * @date 2025/7/30 11:03
     */
    public void deleteKeysAsync(Set<String> keys) {
        if (CollectionUtil.isEmpty(keys)) {
            log.info("keys 为空,不处理");
            return;
        }
        CompletableFuture.runAsync(() -> keys.forEach(key -> {
            List<String> scanKeys = scanKeys("*" + key + "*", 200);
            if (CollectionUtil.isEmpty(scanKeys)) {
                return;
            }
            redisTemplate.delete(scanKeys);
            log.info("删除 {} 个key, 删除的key为: {}", scanKeys.size(), scanKeys);
        }));
    }

    /**
     * 执行 scan 命令,每次扫描的个数不易过大,否则容易导致 redis 出现cpu或内存飙升等情况
     *
     * @author liuqiuyi
     * @date 2025/7/26 15:47
     */
    public List<String> scanKeys(String pattern, int count) {
        List<String> keyResultList = redisTemplate.execute((RedisCallback<List<String>>) connection -> {
            List<String> keys = new ArrayList<>();
            ScanOptions options = ScanOptions.scanOptions()
                    .match(pattern)
                    .count(count)
                    .build();
            try (Cursor<byte[]> cursor = connection.scan(options)) {
                while (cursor.hasNext()) {
                    keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                }
            } catch (Exception e) {
                log.error("Redis SCAN failed, pattern: {}", pattern, e);
            }
            return keys;
        });
        log.info("本次扫描到 {} 个key, 关键字为: {}", CollectionUtil.isEmpty(keyResultList) ? 0 : keyResultList.size(), pattern);
        return keyResultList;
    }
}
