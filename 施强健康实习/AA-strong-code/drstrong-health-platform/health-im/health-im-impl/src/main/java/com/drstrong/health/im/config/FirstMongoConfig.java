package com.drstrong.health.im.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@ConfigurationProperties(prefix = "spring.data.mongodb.first")
public class FirstMongoConfig extends AbstractMongoConfig {

    @Primary
    @Override
    @Bean(name = "mongoTemplate")
    public MongoTemplate getMongoTemplate() throws Exception {
        return new MongoTemplate(mongoDbFactory());
    }

    @Bean(name = "transactionManager")
    MongoTransactionManager transactionManager() throws Exception {
        return new MongoTransactionManager(mongoDbFactory());
    }
}