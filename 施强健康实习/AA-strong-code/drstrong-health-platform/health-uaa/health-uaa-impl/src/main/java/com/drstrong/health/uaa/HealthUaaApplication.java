package com.drstrong.health.uaa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 认证服务
 */
@SpringBootApplication(scanBasePackages = "com.drstrong.health.*")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.drstrong.health.*")
@EnableAsync
public class HealthUaaApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthUaaApplication.class, args);
    }
}
