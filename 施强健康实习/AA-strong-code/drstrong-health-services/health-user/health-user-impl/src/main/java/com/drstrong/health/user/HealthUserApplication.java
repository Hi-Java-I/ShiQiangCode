package com.drstrong.health.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 用户服务
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.drstrong.health"})
@EnableDiscoveryClient
@EnableAsync
@ComponentScan("com.drstrong.health")
public class HealthUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthUserApplication.class, args);
    }
}
