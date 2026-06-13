package com.drstrong.health.uaa.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class RedisConfiguration {
    
    @Bean
    public RedisTemplateFactory redisTemplateFactory(final RedisConnectionFactory redisConnectionFactory) {
        return new RedisTemplateFactory(redisConnectionFactory);
    }
    
    @Bean
    public RedisTemplate<String, Object> genericRedisTemplate(RedisTemplateFactory redisTemplateFactory) {
        return redisTemplateFactory.build(Object.class);
    }
    
}
