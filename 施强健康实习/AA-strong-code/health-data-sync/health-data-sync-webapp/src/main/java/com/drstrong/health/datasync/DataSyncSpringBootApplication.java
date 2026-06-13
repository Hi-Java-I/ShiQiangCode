package com.drstrong.health.datasync;

import com.drstrong.health.redis.utils.RedisUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication(exclude = {MongoAutoConfiguration.class, MongoDataAutoConfiguration.class})
@ComponentScans({
        @ComponentScan("com.drstrong.health.common")
})
@EnableDiscoveryClient
@EnableAsync
@MapperScan("com.drstrong.health.datasync.dao.mybatis")
@Import(RedisUtils.class)
@EnableFeignClients(basePackages = {"com.drstrong.*"})
public class DataSyncSpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(DataSyncSpringBootApplication.class, args);
    }
}
