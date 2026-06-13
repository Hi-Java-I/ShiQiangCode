package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * @Author: zsy
 * @Date: 2026/1/7 14:05
 */
@Getter
public enum SwitchShiftTypeEnum {

    AUTO_SWITCH_WORK_SHIFT(0,"自动切换坐班"),
    MANUAL_SWITCH_WORK_SHIFT(1,"手动切换坐班");



    private final Integer value;
    private final String description;

    SwitchShiftTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

}