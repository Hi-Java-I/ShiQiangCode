package com.drstrong.health.user.properties.strong;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "health")
public class StrongCrmProperties {

    @Value("${health.crmUrl}")
    private String crmUrl;
    @Value("#{'${health.erpDeptTreeIds}'.split(',')}")
    private List<Long> erpDeptTreeIds;

    private Boolean useFeign;
}
