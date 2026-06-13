package com.drstrong.health.datasync.config;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@ConfigurationProperties(prefix = "spring.data.mongodb.hainanim")
public class HaiNanImMongoConfig extends AbstractMongoConfig {

    @Override
    @Bean(name = HaiNanDataConstant.MongoDBTemplateConstant.HAI_NAN_MONGO_IM_TEMPLATE)
    public MongoTemplate getMongoTemplate() throws Exception {
        return new MongoTemplate(mongoDbFactory());
    }
}
