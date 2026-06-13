package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum LaborRelationEnum {
    FLEXIBLE_EMPLOYMENT(0, "灵工"),
    LABOR(1, "劳务");

    private final Integer value;
    private final String description;

    LaborRelationEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static LaborRelationEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isLabor(Integer value) {
        return Objects.equals(LABOR.value, value);
    }

    public static boolean isFlexibleEmployment(Integer value) {
        return Objects.equals(FLEXIBLE_EMPLOYMENT.value, value);
    }
}
