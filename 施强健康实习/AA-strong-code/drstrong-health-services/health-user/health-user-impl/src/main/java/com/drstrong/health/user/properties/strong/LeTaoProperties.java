package com.drstrong.health.user.properties.strong;

import lombok.Data;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "letao")
public class LeTaoProperties implements InitializingBean {

    //请求域名
    @Value("${letao.base.url}")
    private String letaoBaseUrl;


    public static String LETAO_BASE_URL;

    @Override
    public void afterPropertiesSet() throws Exception {
        LETAO_BASE_URL = letaoBaseUrl;
    }

    public static String getUrl(String path) {
        return LETAO_BASE_URL + path;
    }
}
