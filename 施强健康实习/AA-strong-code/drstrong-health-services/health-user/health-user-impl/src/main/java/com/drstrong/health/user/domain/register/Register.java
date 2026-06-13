package com.drstrong.health.user.domain.register;

import com.drstrong.health.user.wechat.WeChatUserInfo;
import lombok.Data;

@Data
public class Register {
    // 用户名
    private String nickname;

    // 真实姓名
    private String realName;

    // 手机号
    private String mobile;

    // 密码
    private String pwd;

    // 盐
    private String salt;

    // 验证码
    private String smsCode;

    // 微信unionId
    private String unionId;

    // 微信openId
    private String openId;

    // 支付宝userId
    private String aliPayUserId;

    // 平台类型
    private Integer platformType;

    // 账号类型
    private Integer accountType;

    // 授权码从redis中获取微信用户信息
    private String authCode;

    // erpId
    private String erpId;

    // 微信用户信息
    private WeChatUserInfo weChatUserInfo;

    // 微信授权码
    private String code;

    private Long companyId;

    private String username;

    private String password;

    //"医助工单类型 1:医助医生 2:测试医助 3:销售医助"
    private Integer workOrderType;
}
