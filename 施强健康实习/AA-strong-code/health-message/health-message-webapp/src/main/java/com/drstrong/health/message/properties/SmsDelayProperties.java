package com.drstrong.health.message.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class SmsDelayProperties {

    @Value("${system.sms.enabled}")
    private Boolean enabled;

    @Value("${system.sms.undisturbed.template}")
    private String undisturbedTemplate;

    @Value("${system.sms.undisturbed.star}")
    private Integer undisturbedStar;

    @Value("${system.sms.undisturbed.end}")
    private Integer undisturbedEnd;

}
