package com.drstrong.health.producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class HealthImMsgProducerApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthImMsgProducerApplication.class, args);
    }

}
