package com.drstrong.health.user.config.mongo.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "mongodb")
public class MultipleMongoProperties {

	private MongodbProperties ehpEmr;
	private MongodbProperties ehp;
}
