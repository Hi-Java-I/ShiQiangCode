package com.drstrong.health.assistant.config;

import com.drstrong.health.assistant.feign.IDataStatisticsFeignClient;
import feign.Feign;
import feign.gson.GsonDecoder;
import feign.gson.GsonEncoder;
import feign.spring.SpringContract;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2024/8/30 20:37
 */
@Configuration
public class FeignApiConfig {
    @Value("${data.statistics.feign.client.url:}")
    private String dataStatisticsUrl;
    @Resource
    private DataStatisticsFeignInterceptor dataStatisticsFeignInterceptor;

    @Bean
    public IDataStatisticsFeignClient iDataStatisticsFeignClient() {
        return Feign.builder()
                .decoder(new GsonDecoder()).encoder(new GsonEncoder())
                .requestInterceptor(dataStatisticsFeignInterceptor)
                .contract(new SpringContract()).target(IDataStatisticsFeignClient.class, dataStatisticsUrl);
    }
}
