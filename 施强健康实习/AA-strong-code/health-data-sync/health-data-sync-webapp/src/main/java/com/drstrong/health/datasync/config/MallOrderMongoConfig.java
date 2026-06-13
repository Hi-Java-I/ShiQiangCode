package com.drstrong.health.datasync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * 商城 mallOrder 的 mongo 配置类
 *
 * @author liuqiuyi
 * @date 2022/11/21 14:10
 */
@Configuration
@ConfigurationProperties(prefix = "spring.data.mongodb.mallorder")
public class MallOrderMongoConfig extends AbstractMongoConfig {

	@Override
	@Bean(name = "mongoMallOrderTemplate")
	public MongoTemplate getMongoTemplate() throws Exception {
		return new MongoTemplate(mongoDbFactory());
	}
}