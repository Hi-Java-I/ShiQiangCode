package com.drstrong.health.uaa.enumeration;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 本服务错误码，范围为11000-11999
 * @author: zhaoyingjie
 * @date: 2021/9/1 16:11
 */
@Getter
@AllArgsConstructor
public enum ServerErrorCodeEnum implements IBaseResult {
    USERNAME_EMPTY_ERROR("11000", "登录用户名不能为空"),
    PASSWORD_EMPTY_ERROR("11001", "登录密码不能为空"),
    REPRESENT_RESIGN("11002", "无权登陆该账号"),
    ERP_ACCOUNT_DIFF("11003", "ERP账号不一致"),
    ERP_LOGIN_ERROR("11004", "登录ERP失败"),
    LOGIN_ERROR("11005", "登录失败"),
    ERP_ACCOUNT_NOT_REGISTERED("11006", "该ERP账号未注册，请联系管理员"),
    ACCOUNT_DISABLED("11006", "该账号已被禁用，请联系管理员"),
    CAPTCHA_VERIFY_ERROR("11007", "验证码错误"),
    ACCOUNT_NOT_EXISTS("11008", "账号不存在"),
    INVALID_PASSWORD("11009", "请检查账号名称和密码是否正确"),
    OVER_LOGIN_FAIL_COUNT("11010", "密码输入错误次数过多，账号锁定30分钟"),
    ;

    private final String code;
    private final String message;
}
