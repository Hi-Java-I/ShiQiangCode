package com.drstrong.health.user.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class WeChatUserInfoVO implements Serializable {
    private static final long serialVersionUID = 427418439846673377L;
    private String openId;
    private String unionId;
    private String nickName;
    private Integer gender;
    private String country;
    private String province;
    private String city;
    private String headUrl;
}
