package com.drstrong.health.message.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 * @Description
 * @Author wxy
 * @Date 2025/12/19 11:15
 **/
@Component
@Data
public class ConstructionAlarmProperties {

    @Value("${construction.alarm.enabled:true}")
    private Boolean enabled;

//    @Value("${construction.alarm.webhook}")
//    private String webhook;

    // 支持多个 webhook
    @Value("#{'${construction.alarm.webhooks}'.split(',')}")
    private List<String> webhooks;

}
