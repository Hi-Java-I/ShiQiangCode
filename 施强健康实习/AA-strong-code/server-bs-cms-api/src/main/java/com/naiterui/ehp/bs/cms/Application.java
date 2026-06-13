package com.naiterui.ehp.bs.cms;

import com.naiterui.common.redis.config.EnableRedisAutoConfiguration;
import com.naiterui.ehp.bs.cms.common.annotation.IgnoreComponentScan;
import com.spring4all.swagger.EnableSwagger2Doc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@EnableCaching
@EnableSwagger2Doc
@EnableFeignClients(basePackages = {"com.naiterui.ehp.bs", "com.drstrong.health", "com.drstrong.health.product.remote" , "com.drstrong.health.postsale.remote"})
@SpringBootApplication(exclude = {
		HibernateJpaAutoConfiguration.class, JpaRepositoriesAutoConfiguration.class})
@ComponentScan(excludeFilters = {@ComponentScan.Filter(value = IgnoreComponentScan.class)})
@ComponentScan("com.naiterui.ehp.bp.constants")
@EnableRedisAutoConfiguration
@EnableDiscoveryClient
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}