package com.drstrong.health.user.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WeChatUserInfoDTO implements Serializable {
    private static final long serialVersionUID = 2856566260212250304L;
    private String openId;
    private String unionId;
    private String nickName;
    private Integer gender;
    private String country;
    private String province;
    private String city;
    private String headUrl;
    private String authCode;
}
