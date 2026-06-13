package com.drstrong.health.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.circuitbreaker.EnableCircuitBreaker;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 消息中心服务
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.drstrong.health"})
@EnableDiscoveryClient
@EnableCircuitBreaker
@ComponentScan("com.drstrong.health")
@EnableAsync
public class MessageSpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(MessageSpringBootApplication.class, args);
    }
}
