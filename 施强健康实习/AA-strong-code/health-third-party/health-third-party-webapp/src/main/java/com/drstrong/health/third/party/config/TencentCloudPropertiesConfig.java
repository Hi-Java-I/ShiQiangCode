package com.drstrong.health.third.party.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author chenglinagliang
 */
@Component
@Data
@ConfigurationProperties(prefix = "tencentcloud")
public class TencentCloudPropertiesConfig {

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
