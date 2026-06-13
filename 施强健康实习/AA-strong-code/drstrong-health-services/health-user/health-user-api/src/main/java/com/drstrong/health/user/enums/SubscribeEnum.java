package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 微信绑定状态枚举
 */
@Getter
@AllArgsConstructor
public enum SubscribeEnum {

    NO(0, "未绑定"),
    YES(1, "已绑定");

    private Integer code;
    private String name;

}
