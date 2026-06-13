package com.drstrong.health.message.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/2/22 15:09
 */

@Component
@Data
public class WholeProcessAlarmProperties {

    @Value("${whole.process.alarm.enabled:true}")
    private Boolean enabled;

    @Value("${whole.process.alarm.webhook:}")
    private String webhook;

    @Value("#{${whole.process.alarm.templates}}")
    private Map<String, String> templates;
}
