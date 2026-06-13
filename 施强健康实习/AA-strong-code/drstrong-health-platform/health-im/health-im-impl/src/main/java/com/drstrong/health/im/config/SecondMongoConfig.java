/*
package com.drstrong.health.im.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

*/
/**
 * mongo次数据源(mdc)
 * prefix需要与配置文件中mdc数据源的配置前缀对应
 *
 * @author sxp
 * @date 2019/07/11
 *//*

@Configuration
@ConfigurationProperties(prefix = "spring.data.mongodb.second")
public class SecondMongoConfig extends AbstractMongoConfig {

    @Override
    @Bean(name = "secondMongoTemplate")
    public MongoTemplate getMongoTemplate() throws Exception {
        return new MongoTemplate(mongoDbFactory());
    }
}*/
