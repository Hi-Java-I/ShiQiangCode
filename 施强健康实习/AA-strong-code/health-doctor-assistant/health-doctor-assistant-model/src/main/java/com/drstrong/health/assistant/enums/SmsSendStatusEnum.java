package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: zsy
 * @Date: 2024/10/24 18:10
 * 短信发送返回前端的状态
 */
@Getter
@AllArgsConstructor
public enum SmsSendStatusEnum {

    /**
     * 短信状态枚举
     */
    FAIL(1, "失败"),
    SUCCESS(0, "成功"),
    ;

    private Integer code;
    private String desc;
}
