package com.drstrong.health.third.party.digitalmarketing.healthway.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class HealthWayProperties {

    @Value("${health-way.appId}")
    private String appId;

    @Value("${health-way.secret}")
    private String secret;

    @Value("${health-way.base-url}")
    private String baseUrl;

    @Value("${health-way.register-url}")
    private String registerUrl;

    @Value("${health-way.single-sign-url}")
    private String singleSignUrl;

    public String getRegisterUrl() {
        return baseUrl + registerUrl;
    }


}
