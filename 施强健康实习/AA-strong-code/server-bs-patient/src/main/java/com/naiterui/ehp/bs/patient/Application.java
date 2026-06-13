package com.naiterui.ehp.bs.patient;

import org.checkerframework.checker.optional.qual.MaybePresent;
import org.mapstruct.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.naiterui.common.redis.config.EnableRedisAutoConfiguration;
import com.naiterui.common.repository.config.EnableMultiMongoTemplateConfiguration;
import com.naiterui.ehp.bp.support.config.EnableHessianAutoConfiguration;
import com.spring4all.swagger.EnableSwagger2Doc;

/**
 * 项 启动
 *
 * @author Amber huamulan@naiterui.com * @date 2018 06 20
 * @since 1.0.0
 */
@EnableDiscoveryClient
@EnableWebMvc
@EnableFeignClients(basePackages = {"com.naiterui.ehp.bs","com.drstrong.health","cn.strong.*"})
@EnableAspectJAutoProxy(exposeProxy = true, proxyTargetClass = true)
// 启动异步
@EnableAsync
// 包扫描 径
@ComponentScan("com.naiterui")
// 启 redis配置
@EnableRedisAutoConfiguration
// 启动hessian
@EnableHessianAutoConfiguration
// 启动多mongo配置
@EnableMultiMongoTemplateConfiguration
//swagger
@EnableSwagger2Doc
@MapperScan("com.naiterui.ehp.bs.patient.mapper")
// 启动spring boot，
@SpringBootApplication(exclude = { MongoAutoConfiguration.class, MongoDataAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class })
public class Application {
    /**
     * 项 启动main 法
     *
     * @param args
     *
     * @date 2018 06 20
     * @since 1.0.0
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
