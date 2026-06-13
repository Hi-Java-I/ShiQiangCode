package com.drstrong.health.file;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {
        "com.drstrong.health.file",
        "com.drstrong.health.uaa" // 添加 uaa 模块的包路径
})
@EnableFeignClients(basePackages = "com.drstrong.health.*")
public class HealthFileApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthFileApplication.class, args);
    }

}
