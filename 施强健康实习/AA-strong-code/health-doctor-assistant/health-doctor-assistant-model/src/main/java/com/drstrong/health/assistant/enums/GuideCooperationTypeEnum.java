package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author huangpeng
 * @description GuideCooperationTypeEnum
 * @since 2024/11/26
 */
@Getter
@AllArgsConstructor
public enum GuideCooperationTypeEnum {

    NONE(0, "无"),
    AI_ASSIST(1, "AI协助"),
    MANUAL_SERVICE(2, "人工服务");

    private Integer code;
    private String desc;
}
