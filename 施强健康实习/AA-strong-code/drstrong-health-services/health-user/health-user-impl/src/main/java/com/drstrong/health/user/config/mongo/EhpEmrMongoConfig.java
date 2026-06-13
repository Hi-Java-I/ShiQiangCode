package com.drstrong.health.user.config.mongo;

import com.drstrong.health.user.config.mongo.props.MultipleMongoProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;


@Configuration
@EnableConfigurationProperties(MultipleMongoProperties.class)
@EnableMongoRepositories(basePackages = "com.drstrong.health.user.dao.mongo.ehpemr",
		mongoTemplateRef = "ehpEmrMongoTemplate")
public class EhpEmrMongoConfig {

}
