package com.drstrong.health.user.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 本服务错误码，范围为10000-10999
 * @author: Mars
 * @date: 2021/9/1 16:11
 */
@Getter
@AllArgsConstructor
public enum ServerErrorCodeEnum implements IBaseResult {
    PHONE_FORMAT_ERROR("10000", "手机格式错误"),
    PHONE_EMPTY_ERROR("10001", "手机号为空"),
    FAIL_GET_WECHAT_INFO("10004", "获取微信信息失败,请重新授权"),
    FAIL_BIND_WEIXIN_INFO("10005", "您已关联过其他微信，不能绑定该微信"),
    WECHAT_ALREADY_REGISTER_ERROR("10006", "您的微信已注册过账号，请使用已有账号登录"),
    ACCOUNT_DISABLED("10007", "该账号已被禁用"),
    USER_NOT_EXIST("10008", "用户不存在"),
    USER_EXIST("10009", "用户已存在"),
    INCOMPLETE_IDENTITY_INFORMATION("10010", "身份信息不完整"),
    PARAM_ERROR("10010", "参数异常"),

    // 前端根据code判断显示小程序弹窗，慎改
    PHONE_ALREADY_BIND_ERROR("4bfbd", "该手机已绑定医生账号，请使用其他手机号登录或联系客服"),
    ERP_ACCOUNT_STATUS_ERROR("10100", "ERP账号已被禁用"),
    ERP_ACCOUNT_NOT_EXISTS("10101", "ERP账号不存在"),
    PASSWORD_EMPTY("10102", "密码不能为空"),
    PASSWORD_INVALID("10102", "密码中必须包含大小写字母、数字"),


    REPEAT_ERROR("10995", "请勿重复操作"),
    SYS_ERROR("10996", "系统错误"),
    DATA_NOT_EXIST("10997", "暂无数据"),
    DATA_EXIST("10998", "数据已存在"),
    DATA_ERROR("10999", "数据异常"),

    REVERSE_CONFIRMED("10401", "当前预约已确认"),
    REVERSE_CANCELED("10404", "当前预约已取消"),


    FACE_MAX_TIMES_EXCEEDED("10600", "人脸识别次数超出最大上限，请联系客服"),
    // 前端根据code判断显示是否需要人脸识别 慎改
    NEED_AUTH_FACE("14060108", "需要进行人脸识别"),

    MEDICATION_ADVICE_CONFIRMED_INFORMATION("14060200", "您已确认信息"),

    ;

    private final String code;
    private final String message;
}
