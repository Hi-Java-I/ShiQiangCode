package com.drstrong.health.third.party.tax.linlong.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:45
 */
@Data
@Component
public class LinLongProperties {

    @Value("${lin-long.read-timeout:60000}")
    private Integer readTimeout;

    @Value("${lin-long.base-url}")
    private String baseUrl;

    @Value("${lin-long.auth-url}")
    private String authUrl;

    @Value("${lin-long.user-status-query-url}")
    private String userStatusQueryUrl;

    @Value("${lin-long.user-batch-url}")
    private String userBatchUrl;

    @Value("${lin-long.user-biz-status-url}")
    private String userBizStatusUrl;

    @Value("${lin-long.user-file-url}")
    private String userFileUrl;

    @Value("${lin-long.contract-apply-url}")
    private String contractApplyUrl;

    @Value("${lin-long.contract-upload-url}")
    private String contractUploadUrl;

    @Value("${lin-long.user-contract-list-query-url}")
    private String userContractListQueryUrl;

    @Value("${lin-long.appId}")
    private String appId;

    @Value("${lin-long.appKey}")
    private String appKey;

    @Value("#{${lin-long.tenantIdMap}}")
    private HashMap<Integer,Integer> tenantIdMap;

    @Value("#{${lin-long.strongContractMap}}")
    private HashMap<String,Integer> strongContractMap;

    public String getAuthUrl() {
        return baseUrl + authUrl;
    }

    public String getUserStatusQueryUrl() {
        return baseUrl + userStatusQueryUrl;
    }

    public String getUserBatchUrl() {
        return baseUrl + userBatchUrl;
    }

    public String getUserFileUrl() {
        return baseUrl + userFileUrl;
    }

    public String getContractApplyUrl() {
        return baseUrl + contractApplyUrl;
    }
    public String getContractUploadUrl() {
        return baseUrl + contractUploadUrl;
    }

    public String getUserContractListQueryUrl() {
        return baseUrl + userContractListQueryUrl;
    }

    public String getUserBizStatusUrl() {
        return baseUrl + userBizStatusUrl;
    }
}
