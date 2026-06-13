package com.drstrong.health.third.party.push.getui.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:45
 */
@Data
@Component
public class GeTuiProperties {

    @Value("${ge-tui.read-timeout:60000}")
    private Integer readTimeout;

    @Value("${ge-tui.base-url}")
    private String baseUrl;

    @Value("${ge-tui.auth-url}")
    private String authUrl;

    @Value("${ge-tui.singleCid-url}")
    private String singleCidUrl;

    @Value("${ge-tui.appId}")
    private String appId;

    @Value("${ge-tui.appKey}")
    private String appKey;

    @Value("${ge-tui.masterSecret}")
    private String masterSecret;

    public String getAuthUrl() {
        return baseUrl + appId + authUrl;
    }

    public String getSingleCidUrl() {
        return baseUrl + appId + singleCidUrl;
    }
}
