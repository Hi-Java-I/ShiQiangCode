package com.naiterui.ehp.bs.emr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.naiterui.common.redis.config.EnableRedisAutoConfiguration;
import com.naiterui.common.repository.core.BaseJpaRespositoryImpl;
import com.naiterui.common.repository.core.BaseMongoRepositoryImpl;
import com.spring4all.swagger.EnableSwagger2Doc;

/**
 * 项目启动入口
 *
 * @date 2017年09月09日
 * @since 1.0.0
 */
@EnableWebMvc
@EnableRedisAutoConfiguration
@EnableAsync
@EnableFeignClients(basePackages = {"com.drstrong.health","com.naiterui.ehp.bs.emr"})
@EnableSwagger2Doc
@ComponentScan("com.naiterui")
@SpringBootApplication
@EntityScan("com.naiterui.ehp.bs.emr")
@EnableMongoRepositories(basePackages = {"com.naiterui.ehp.bs.emr.repository.mongo"}, repositoryBaseClass = BaseMongoRepositoryImpl.class)
@EnableJpaRepositories(basePackages = {"com.naiterui.ehp.bs.emr.repository.mysql"}, repositoryBaseClass = BaseJpaRespositoryImpl.class)
public class Application {

    /**
     * 项目启动main方法
     *
     * @param args the input arguments
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
