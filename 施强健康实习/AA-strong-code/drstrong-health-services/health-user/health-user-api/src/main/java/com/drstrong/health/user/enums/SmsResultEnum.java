package com.drstrong.health.user.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SmsResultEnum implements IBaseResult {
    // 医生错误码后续是否考虑与患者端登录方式相同
    SMS_PHONE_ACT_ERROR("10030", "发送短信操作码错误"),
    SIGN_VALID_ERROR("10031", "签名异常"),
    REGIST_EXSIT("10032", "手机号已经注册"),


    LOGIN_NOT_EXSIT("10033", "手机号未注册!"),
    DOCTOR_ACCOUNT_NOT_NOMAL("10034", "您的帐号存在异常已被冻结"),
    SMS_PHONE_MAX_FREQUENCY("10035", "操作过于频繁，请1分钟后再试！"),
    SMS_PHONE_VALID_MAX_COUNT("10036", "验证码输入错误次数过多，账号暂时锁定，请10分钟后再试"),
    SMS_PHONE_MAX_COUNT("10037", "发送短信超过总量限制，请明天再试!"),
    SMS_CODE_EMPTY_ERROR("10038", "验证码不能为空"),
    SMS_PHONE_VALID_ERROR("10039", "验证码不正确"),
    SAME_PHONE_ERROR("10040", "不能绑定原手机号"),
    PHONE_EXIST_ERROR("10041", "手机号已被绑定"),;
    private final String code;
    private final String message;
}
