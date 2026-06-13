package com.drstrong.health.redis.common;

import com.drstrong.health.redis.serialize.CustomerSerialize;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: RedisTemplate工厂
 * @author: Mars
 * @date: 2021/9/9 9:52
 */
public class RedisTemplateFactory {
    
    private final RedisConnectionFactory redisConnectionFactory;
    
    private final Map<Class, RedisTemplate> templateMap = new HashMap<>();
    
    public RedisTemplateFactory(final RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    public synchronized <T> RedisTemplate<String, T> build(Class<T> type) {
        RedisTemplate<String, T> template = templateMap.get(type);
        if (Objects.nonNull(template)) {
            return template;
        }
//        RedisSerializer<T> serializer = new KryoRedisSerializer<>();
        CustomerSerialize serializer = new CustomerSerialize(); // 茴茴项目的序列化器
        template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
//        template.setKeySerializer(RedisSerializer.string());
//        template.setKeySerializer(RedisSerializer.string());
//        template.setHashKeySerializer(RedisSerializer.string());
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);
        template.afterPropertiesSet();
        templateMap.put(type, template);
        return template;
    }
    
}
