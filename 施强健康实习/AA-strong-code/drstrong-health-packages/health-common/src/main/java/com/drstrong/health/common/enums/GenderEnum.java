package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum GenderEnum {

    UNKNOWN(0, "女"),
    MALE(1, "男"),
    FEMALE(2, "未知");

    private final Integer code;
    private final String description;

    GenderEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static String getDescriptionByCode(Integer code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .map(e -> e.description)
                .findFirst()
                .orElse(GenderEnum.UNKNOWN.description);
    }
}
