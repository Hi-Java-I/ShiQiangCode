package com.drstrong.health.cure.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : 临时环境配置 </p>
 */
@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "health.cure")
public class EnvProperties {
    private Boolean env;
}
