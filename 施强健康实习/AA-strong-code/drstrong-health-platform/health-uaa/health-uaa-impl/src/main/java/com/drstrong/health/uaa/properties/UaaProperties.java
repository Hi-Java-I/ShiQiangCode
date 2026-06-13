package com.drstrong.health.uaa.properties;

import com.drstrong.health.uaa.domain.captcha.CaptchaConfig;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : UAA配置 </p>
 */
@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "health")
public class UaaProperties {

    @Value("${health.erpUrl}")
    private String erpUrl;

    @Value("${health.crmUrl}")
    private String crmUrl;

    @Value("${health.daTokenExpired}")
    private Long daTokenExpired;

    @Value("${health.treasurerTokenExpired}")
    private Long treasurerTokenExpired;

    private Integer loginFailCount = 10;

    private CaptchaConfig captchaConfig;

    public Long getDaTokenExpired() {
        return null == daTokenExpired ? 86400 : daTokenExpired;
    }
    public Long getTreasurerTokenExpired() {
        return null == treasurerTokenExpired ? 86400 : treasurerTokenExpired;
    }

    public CaptchaConfig getCaptchaConfig() {
        return null != captchaConfig ? captchaConfig : new CaptchaConfig();
    }
}
