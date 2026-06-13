package com.drstrong.health.cure.config;

import com.drstrong.health.cure.feign.HospitalAppointmentFeign;
import feign.Feign;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.gson.GsonDecoder;
import feign.gson.GsonEncoder;
import feign.spring.SpringContract;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: zsy
 * @Date: 2024/12/6 11:35
 */
@Configuration
public class FeignApiPlatformConfig implements RequestInterceptor {
    @Value("${api.platform.feign.client.url:https://smarthospitaldev.drstrong.cn/service-center}")
    private String apiPlatformUrl;

    @Bean
    public HospitalAppointmentFeign hospitalAppointmentFeign() {
        return Feign.builder()
                .decoder(new GsonDecoder()).encoder(new GsonEncoder())
                .contract(new SpringContract())
                .target(HospitalAppointmentFeign.class, apiPlatformUrl);
    }

    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("content-type", "application/json");
    }

}