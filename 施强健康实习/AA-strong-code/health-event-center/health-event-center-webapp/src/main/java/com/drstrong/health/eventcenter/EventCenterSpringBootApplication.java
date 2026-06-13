package com.drstrong.health.eventcenter;

import cn.hutool.core.date.StopWatch;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/8 15:39.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableAspectJAutoProxy
//@MapperScan("com.drstrong.health.eventcenter")
@EnableFeignClients(basePackages = {"com.drstrong.health"})
public class EventCenterSpringBootApplication {
    public static void main(String[] args) {
        StopWatch st = new StopWatch();
        st.start("测试springboot启动");
        SpringApplication.run(EventCenterSpringBootApplication.class, args);
        st.stop();
        System.out.println("项目启动时间为：" + st.getTotalTimeMillis());
    }
}
