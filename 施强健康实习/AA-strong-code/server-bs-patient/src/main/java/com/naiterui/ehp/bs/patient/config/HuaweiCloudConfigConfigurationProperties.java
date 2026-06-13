package com.naiterui.ehp.bs.patient.config;

import lombok.Data;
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
    private String ivsEndPoint;
    @NotNull
    private String ak;
    @NotNull
    private String sk;
}
