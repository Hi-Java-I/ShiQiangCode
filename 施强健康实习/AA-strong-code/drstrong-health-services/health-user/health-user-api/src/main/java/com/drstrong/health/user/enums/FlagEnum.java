package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 微信绑定状态枚举
 */
@Getter
@AllArgsConstructor
public enum FlagEnum {

    NORMAL(0, "正常"),
    UNSUBSCRIBE(3, "未关注公众号"),
    INVALID_OPENID(4, "未关注公众号"),

    UNSUBSCRIBE_INIT(31, "未关注公众号，已初始化");

    private Integer code;
    private String name;

}
