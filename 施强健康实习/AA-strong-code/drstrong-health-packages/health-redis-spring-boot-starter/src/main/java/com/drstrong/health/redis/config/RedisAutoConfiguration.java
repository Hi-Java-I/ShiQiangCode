package com.drstrong.health.redis.config;

import com.drstrong.health.redis.common.RedisTemplateFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class RedisAutoConfiguration {
    
    @Bean
    @ConditionalOnMissingBean
    public RedisTemplateFactory redisTemplateFactory(final RedisConnectionFactory redisConnectionFactory) {
        return new RedisTemplateFactory(redisConnectionFactory);
    }
    
    @Bean
    @ConditionalOnMissingBean
    public RedisTemplate<String, Object> genericRedisTemplate(RedisTemplateFactory redisTemplateFactory) {
        return redisTemplateFactory.build(Object.class);
    }

}
