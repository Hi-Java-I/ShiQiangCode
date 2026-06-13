package com.drstrong.health.message.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Data
public class SystemAlarmProperties {
    @Value("${system.alarm.enabled}")
    private Boolean enabled;

    @Value("${system.alarm.webhook}")
    private String webhook;

    @Value("#{${system.alarm.templates}}")
    private Map<String, String> templates;
}
