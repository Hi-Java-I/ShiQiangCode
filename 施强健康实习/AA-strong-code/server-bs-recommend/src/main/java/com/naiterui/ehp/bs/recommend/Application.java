package com.naiterui.ehp.bs.recommend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.naiterui.common.redis.config.EnableRedisAutoConfiguration;
import com.naiterui.common.repository.config.EnableMultiMongoTemplateConfiguration;
import com.naiterui.common.repository.core.BaseMongoRepositoryImpl;
import com.naiterui.ehp.bp.support.config.EnableHessianAutoConfiguration;
import com.spring4all.swagger.EnableSwagger2Doc;

/**
 * 项目启动入口
 *
 * @date 2017年09月09日
 * @since 1.0.0
 */

@EnableDiscoveryClient
@EnableWebMvc
//启动异步
@EnableAsync
@EnableFeignClients(basePackages = {"com.drstrong.health", "com.naiterui.ehp.bs.recommend.remote", "cn.strong.letao.msg.center.remote.api"})
@EnableSwagger2Doc
//包扫描路径
@ComponentScan("com.naiterui")
//启用redis配置
@EnableRedisAutoConfiguration
//启动hessian
@EnableHessianAutoConfiguration
//启动多mongo配置
@EnableMultiMongoTemplateConfiguration
@EnableMongoRepositories(mongoTemplateRef = "ehpMongoTemplate", basePackages = { "com.naiterui.ehp.bs.recommend.repository.mongo" }, repositoryBaseClass = BaseMongoRepositoryImpl.class)
//启动spring boot
@SpringBootApplication(exclude = { MongoAutoConfiguration.class, MongoDataAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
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