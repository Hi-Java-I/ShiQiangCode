package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信状态枚举
 *
 * @Author ：leonis wu
 * @Date ： Created in 11:46 2024/10/10
 * @Description： 短信状态枚举
 * @Modified By：
 */
@Getter
@AllArgsConstructor
public enum SmsStatusEnum {

    /**
     * 短信状态枚举
     */
    SUCCESS(1, "成功"),
    FAIL(0, "失败"),
    ;

    private Integer code;
    private String desc;
}
