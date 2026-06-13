package com.drstrong.health.uaa.domain.login;

import lombok.Data;

@Data
public class Login {

    /**
     * 登录方式 ：1 手机登录 2 微信登录 3 密码登录 4 内部登录 5 支付宝登录
     * @see com.drstrong.health.uaa.enumeration.LoginTypeEnum
     */
    private Integer loginType;

    /**
     * 平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝
     */
    private Integer platformType;

    /**
     * 账号类型：1 患者 2 医生 3 销售 4 医生助手  5 合作医院
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    private Integer accountType;

    /**
     * 设备号  mac地址
     */
    private String deviceSN;

    private String mobile;

    private String userName;

    private String password;

    private String unionId;

    private String code;

    private String smsCode;

    private String ip;

    private String model;

    private String encryptedData;

    private String iv;

    private String authCode;

    private boolean isWechatPhone = false;

    private boolean isAliPayPhone = false;

    private String captcha;

    private String captchaUuId;
}
