package com.drstrong.health.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关服务
 */
@SpringBootApplication
@EnableDiscoveryClient
public class HealthGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthGatewayApplication.class, args);
    }
}
