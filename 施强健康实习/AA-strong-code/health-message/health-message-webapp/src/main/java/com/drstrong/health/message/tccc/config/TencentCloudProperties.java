package com.drstrong.health.message.tccc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author lx
 * @date 2023/2/3 11:22
 */
@Component
@Data
@ConfigurationProperties(prefix = "tencentcloud")
public class TencentCloudProperties {

    /**
     * 应用 ID，可以查看 https://console.cloud.tencent.com/ccc
     */
    private Long sdkAppId;

    /**
     * 秘钥Id，可以查看 https://console.cloud.tencent.com/cam/capi
     */
    private String secretId;

    /**
     * 秘钥key，可以查看 https://console.cloud.tencent.com/cam/capi
     */
    private String secretKey;
}
