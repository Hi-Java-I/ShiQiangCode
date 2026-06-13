package com.drstrong.health.cure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableFeignClients(basePackages = {"com.drstrong.health.cure","com.drstrong.health.product.remote.api.product",
        "com.drstrong.health.user.api", "com.drstrong.health.imapi.api", "com.drstrong.health.uaa.api",
        "com.drstrong.health.cooperation.hospital.remote.api", "com.drstrong.health.assistant.remote.api",
        "com.drstrong.health.payment.remote.api", "com.drstrong.health.order.remote.api", "com.drstrong.health.finance.remote.api",
        "com.drstrong.health.message.remote.api", "com.drstrong.health.eventtrace.remote.api","com.drstrong.health.third.party.remote.api"})

@EnableDiscoveryClient
@EnableAsync
@ComponentScans({
        @ComponentScan("com.drstrong.health.cure.*"),
        @ComponentScan("com.drstrong.health.eventtrace.*"),
        @ComponentScan("com.drstrong.health.common.exception"),
        @ComponentScan("com.naiterui.ehp.bp.constants")
})
public class CureApplication {

    public static void main(String[] args) {
        SpringApplication.run(CureApplication.class, args);
    }

}
