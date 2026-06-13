package com.drstrong.health.datasync.config;

import lombok.Data;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

@Data
public abstract class AbstractMongoConfig {

    private String uri;

    public MongoDatabaseFactory mongoDbFactory() throws Exception {
        return new SimpleMongoClientDatabaseFactory(uri);
    }

    abstract public MongoTemplate getMongoTemplate() throws Exception;
}