package com.drstrong.health.uaa.wechat.result;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 微信开放平台用户信息
 * @Author: zhoupeipei
 * @Date： 2019/1/18 
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WeChatUserInfo extends BaseResult implements Serializable {
    private static final long serialVersionUID = 5041859334035496303L;
    @JsonProperty("openid")
    private String openId;
    @JsonProperty("unionid")
    private String unionId;
    @JsonProperty("nickname")
    private String nickName;
    @JsonProperty("sex")
    private Integer gender;
    private String country;
    private String province;
    private String city;
    @JsonProperty("headimgurl")
    private String headUrl;
}
