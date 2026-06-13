package com.naiterui.ehp.bs.wechat.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhoupeipei
 * @date 2019-07-02 15:28
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class JsSdkVO implements Serializable {
    private static final long serialVersionUID = 7548397282790732528L;
    @JsonProperty("appid")
    private String appId;
    private String noncestr;
    private String url;
    private Long timestamp;
    @JsonProperty("jsapi_ticket")
    private String jsapiTicket;
    private String signature;
}
