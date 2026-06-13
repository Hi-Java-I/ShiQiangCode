package com.drstrong.health.user.config.mongo;

import com.drstrong.health.user.config.mongo.props.MultipleMongoProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

@Configuration
public class MultipleMongoConfig {

	@Autowired
    private MultipleMongoProperties mongoProperties;

	@Primary
	@Bean(name = "ehpEmrMongoTemplate")
	public MongoTemplate emrMongoTemplate() {
		return new MongoTemplate(ehpEmrMongoDbFactory());
	}

	@Bean(name = "ehpMongoTemplate")
	public MongoTemplate secondaryMongoTemplate() {
        return new MongoTemplate(ehpMongoDbFactory());
	}

	@Primary
	@Bean
	public MongoDatabaseFactory ehpEmrMongoDbFactory() {
		return new SimpleMongoClientDatabaseFactory(this.mongoProperties.getEhpEmr().getUrl());
	}

	@Bean
	public MongoDatabaseFactory ehpMongoDbFactory() {
		return new SimpleMongoClientDatabaseFactory(this.mongoProperties.getEhp().getUrl());
	}
}