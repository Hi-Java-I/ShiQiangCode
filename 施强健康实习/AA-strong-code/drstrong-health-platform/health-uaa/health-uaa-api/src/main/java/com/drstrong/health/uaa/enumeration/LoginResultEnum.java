package com.drstrong.health.uaa.enumeration;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LoginResultEnum implements IBaseResult {
    /// 10000
    PHONE_FORMAT_ERROR("10000", "手机格式错误"),
    PHONE_EMPTY_ERROR("10001", "手机号为空"),

    SMS_CODE_EMPTY_ERROR("10002", "验证码为空"),
    SMS_PHONE_VALID_ERROR("10003", "验证码不正确"),
    FAIL_GET_WECHAT_INFO("10004", "获取微信信息失败,请重新授权"),
    FAIL_GET_ALIPAY_INFO("10014", "获取支付宝信息失败,请重新授权"),
    FAIL_DECRYPT("10015", "解密失败"),
    ACCOUNT_DISABLED("10005", "账号已被禁用"),
    ACCOUNT_NOT_EXISTS("10006", "账号不存在"),




    ;
    private final String code;
    private final String message;

}
