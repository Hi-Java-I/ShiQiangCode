package com.drstrong.health.im;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;
import org.springframework.stereotype.Component;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@SpringBootApplication
@EnableSwagger2
@EnableFeignClients(basePackages={"com.drstrong.health", "cn.strong.*"})
@EnableDiscoveryClient
@ComponentScans({
        @ComponentScan("com.drstrong.health.im.*"),
        @ComponentScan("com.drstrong.health.common.exception")
})
public class HealthImServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthImServiceApplication.class, args);
    }

}
