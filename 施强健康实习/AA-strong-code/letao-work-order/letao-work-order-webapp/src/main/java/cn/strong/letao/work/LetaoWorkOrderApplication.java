package cn.strong.letao.work;

import cn.strong.common.utils.PropertiesUtil;
import com.dtp.core.spring.EnableDynamicTp;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/8 15:39.
 */
@EnableDynamicTp
@SpringBootApplication
@EnableFeignClients(basePackages = {
        "cn.strong.org.client.feign","cn.strong.letao.work.order.core.remote","cn.strong.letao.msg.center.remote.api",
        "cn.strong.letao.app.center.remote.api", "cn.strong.letao.work.task.remote", "cn.strong.letao.org.center.remote.api",
        "com.drstrong.health.eventtrace.remote.api", "cn.strong.letao.work.order.feign", "cn.strong.letao.work.order.feign",
        "cn.strong.letao.work.task.feign"
})
@EnableDiscoveryClient
@ServletComponentScan
public class LetaoWorkOrderApplication {
    public static void main(String[] args) {
        PropertiesUtil.putServerBootstrapTime();
        System.setProperty("log4j2.isThreadContextMapInheritable", Boolean.TRUE.toString());
        SpringApplication.run(LetaoWorkOrderApplication.class, args);
    }
}
