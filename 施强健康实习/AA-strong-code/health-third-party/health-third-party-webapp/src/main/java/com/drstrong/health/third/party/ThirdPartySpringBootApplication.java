package com.drstrong.health.third.party;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/8 15:39.
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.drstrong.health", "cn.strong.letao.work.order", "cn.strong.letao.msg.center","cn.strong.*"})
@EnableDiscoveryClient
@ComponentScan("com.drstrong.health")
@EnableRetry
@EnableAsync
public class ThirdPartySpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(ThirdPartySpringBootApplication.class, args);
    }
}
