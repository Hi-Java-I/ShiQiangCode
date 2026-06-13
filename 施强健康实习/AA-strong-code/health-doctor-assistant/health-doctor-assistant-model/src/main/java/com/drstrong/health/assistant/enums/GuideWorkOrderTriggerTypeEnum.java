package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author huangpeng
 * @description GuideWorkOrderTriggerTypeEnum
 * @since 2024/11/26
 */
@Getter
@AllArgsConstructor
public enum GuideWorkOrderTriggerTypeEnum {

    AI_ASSIST(1, "AI协助"),
    MANUAL_SERVICE(2, "人工服务"),
    NO_REPLY(3, "未回复");

    private Integer code;

    private String desc;
}
