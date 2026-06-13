package com.drstrong.health.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableFeignClients(basePackages = {"com.drstrong.health"})
@EnableDiscoveryClient
@EnableAsync
public class DoctorAssistantSpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(DoctorAssistantSpringBootApplication.class, args);
    }
}
