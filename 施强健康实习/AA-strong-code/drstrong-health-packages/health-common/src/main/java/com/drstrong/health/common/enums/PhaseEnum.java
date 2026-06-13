package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum PhaseEnum {
    ONE(1, "1阶段"),
    TWO(2, "2阶段"),
    THREE(3, "3阶段"),
    ;

    private final Integer value;
    private final String description;

    PhaseEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }


}
