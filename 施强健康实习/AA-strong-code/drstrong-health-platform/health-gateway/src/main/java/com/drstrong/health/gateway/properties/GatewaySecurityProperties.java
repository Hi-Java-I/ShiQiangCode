package com.drstrong.health.gateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : Gateway配置 </p>
 */
@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "health.gateway")
public class GatewaySecurityProperties {
    private List<String> whiteList;

    private Boolean logEnable;

    private Boolean urlPermissionsEnable;

    private Map<String, List<String>> urlPermissions;

    private ClientCredentialsProperties clientCredentials;
}
