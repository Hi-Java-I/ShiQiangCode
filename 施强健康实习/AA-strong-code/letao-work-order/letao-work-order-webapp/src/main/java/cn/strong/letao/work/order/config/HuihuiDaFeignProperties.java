package cn.strong.letao.work.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/26 13:52.
 */
@Configuration
@ConfigurationProperties(prefix = "huihui.da.feign.client")
@Data
public class HuihuiDaFeignProperties {
    private String url = "https://apitest1.drstrong.cn/health-doctor-assistant";
    private String accessToken = "123";
    private String serviceName = "health-doctor-assistant";
}
