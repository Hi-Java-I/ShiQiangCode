package com.drstrong.health.datasync.config;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@ConfigurationProperties(prefix = "spring.data.mongodb.hainanemr")
public class HaiNanEmrMongoConfig extends AbstractMongoConfig {

    @Override
    @Bean(name = HaiNanDataConstant.MongoDBTemplateConstant.HAI_NAN_MONGO_EMR_TEMPLATE)
    public MongoTemplate getMongoTemplate() throws Exception {
        return new MongoTemplate(mongoDbFactory());
    }
}