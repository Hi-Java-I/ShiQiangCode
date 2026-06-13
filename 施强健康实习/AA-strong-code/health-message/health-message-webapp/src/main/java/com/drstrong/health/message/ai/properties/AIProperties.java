package com.drstrong.health.message.ai.properties;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:45
 */
@Data
@Component
public class AIProperties {

    @Value("${ai.read-timeout:60000}")
    private Integer readTimeout;

    @Value("${ai.base-url}")
    private String baseUrl;

    @Value("${ai.expire-time:15}")
    private Integer expireTime;

    @Value("${ai.expire-diff-time:5}")
    private Integer expireDiffTime;

    @Value("${ai.use-frequent-cue:AI小君努力中，请稍后再试}")
    private String useFrequentCue;

    @Value("${ai.domain.url:http://192.168.21.135:8192}")
    private String aiDomainUrl;

    @Value("${ai.lekeApi.url:/doctor_assistant.html}")
    private String aiApiUrl;

    @ApolloJsonValue("${ai.version.addPatientInfo.bdUcIds.config:[]}")
    private List<Long> addPatientInfoBdUcIds;

}
