package com.drstrong.health.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 环信配置
 */
@Component
@Data
@ConfigurationProperties(prefix = "im.easemob")
public class EmProperties {
    /**
     * 环信rest服务域名。
     * 该信息为可选，可以不进行设置，Server SDK会自动根据appkey请求到对应的rest服务的baseUri。
     */
    private String baseUri;
    /**
     * APP的唯一标识
     */
    private String appkey;
    /**
     * App认证id
     */
    private String clientId;
    /**
     * App认证secret;
     */
    private String clientSecret;
    /**
     * 空闲回收时间;
     */
    private int maxIdleTime = 10000;

}
