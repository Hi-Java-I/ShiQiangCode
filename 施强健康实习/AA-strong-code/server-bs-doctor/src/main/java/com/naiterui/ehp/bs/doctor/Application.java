package com.naiterui.ehp.bs.doctor;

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
 * 项目启动入口
 *
 * @date 2017年09月09日
 * @since 1.0.0
 */
@EnableDiscoveryClient
@EnableWebMvc
@EnableSwagger2Doc
@EnableFeignClients(basePackages = {"com.naiterui.ehp.bs","com.drstrong.health","cn.strong.*"})

@EnableAspectJAutoProxy(exposeProxy = true, proxyTargetClass = true)
//启动异步
@EnableAsync
//包扫描路径
@ComponentScan(basePackages = {"com.naiterui", "com.drstrong.health.redis", "com.drstrong.health.rocket.delay.producer"})
//启用redis配置
@EnableRedisAutoConfiguration
//启动hessian
@EnableHessianAutoConfiguration
//启动多mongo配置
@EnableMultiMongoTemplateConfiguration
//启动spring boot，
@SpringBootApplication(exclude = { MongoAutoConfiguration.class, MongoDataAutoConfiguration.class, HibernateJpaAutoConfiguration.class })
@MapperScan("com.naiterui.ehp.bs.doctor.dao.cooperation.hospital")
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
        try {
            SpringApplication.run(Application.class, args);
            System.out.println("ok");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}