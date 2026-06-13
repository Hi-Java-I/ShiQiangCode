package com.drstrong.health.order;

import cn.strong.mybatis.config.StrongMybatisPlusExtendConfiguration;
import com.naiterui.common.redis.config.EnableRedisAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/8 15:39.
 */
@SpringBootApplication(exclude = StrongMybatisPlusExtendConfiguration.class)
@EnableFeignClients(basePackages = {"com.drstrong.health"})
@EnableDiscoveryClient
@EnableAsync
//启用redis配置
@EnableRedisAutoConfiguration
@ComponentScan({"com.drstrong.health","com.naiterui.common"})
public class OrderSpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderSpringBootApplication.class, args);
        System.out.println("started!!!");
    }
}
