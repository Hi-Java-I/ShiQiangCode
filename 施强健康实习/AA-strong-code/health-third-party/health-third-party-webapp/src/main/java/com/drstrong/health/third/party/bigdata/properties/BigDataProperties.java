package com.drstrong.health.third.party.bigdata.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/01 10:00
 */
@Component
@Data
@Slf4j
public class BigDataProperties {

    @Value("${bigdata.api.serviceDoctorAssistant.url}")
    private String serviceDoctorAssistantUrl;

    @Value("${bigdata.api.servicePatientUrl.url}")
    private String servicePatientUrl;

    @Value("${bigdata.api.appId}")
    private String appid;

}
