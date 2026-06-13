package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum AdvanceMedicalRecordStateEnum {
    TO_BE_CONFIRMED(0, "待确认"),
    CONFIRMED(1, "已确认"),
    REJECT(2, "驳回"),
    LOSE_EFFICACY(3, "失效");

    private final Integer value;
    private final String description;

    AdvanceMedicalRecordStateEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
}
