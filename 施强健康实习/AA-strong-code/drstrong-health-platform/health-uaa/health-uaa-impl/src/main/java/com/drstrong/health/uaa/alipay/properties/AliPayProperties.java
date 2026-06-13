package com.drstrong.health.uaa.alipay.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "alipay")
public class AliPayProperties {
    /**
     * 账号id
     */
    private String appId;

    /**
     * 接口加密密钥
     */
    private String decryptKey;

    /**
     * 应用私钥
     */
    private String appPrivateKey;

    /**
     * 支付宝公钥
     */
    private String aliPayPublicKey;

    /**
     * 应用公钥 暂时用不到
     */
    private String appPublicKey;

}
