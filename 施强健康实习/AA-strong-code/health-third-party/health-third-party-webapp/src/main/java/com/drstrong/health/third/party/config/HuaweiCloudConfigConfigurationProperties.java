package com.drstrong.health.third.party.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;

/**
 * 华为二要素认证
 */
@Component
@ConfigurationProperties(prefix = "huaweicloud")
@Validated
@Data
public class HuaweiCloudConfigConfigurationProperties {

    @NotNull
    @Value("${huaweicloud.ivsEndPoint}")
    private String ivsEndPoint;

    @NotNull
    @Value("${huaweicloud.ak}")
    private String ak;

    @NotNull
    @Value("${huaweicloud.sk}")
    private String sk;
}
