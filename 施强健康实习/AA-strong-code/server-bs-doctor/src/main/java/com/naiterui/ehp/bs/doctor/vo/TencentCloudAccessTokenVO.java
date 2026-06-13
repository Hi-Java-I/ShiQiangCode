package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/4/29 19:55
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TencentCloudAccessTokenVO implements Serializable {

    private static final long serialVersionUID = -4763085778117594913L;

    private String transactionTime;

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expire_time")
    private String expireTime;

    @JsonProperty("expire_in")
    private String expireIn;
}
