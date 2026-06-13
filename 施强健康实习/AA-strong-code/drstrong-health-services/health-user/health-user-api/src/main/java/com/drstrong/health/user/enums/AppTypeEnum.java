package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum AppTypeEnum {
    GENERAL(0, "通用"),
    PROJECT(1, "项目");

    private final Integer value;
    private final String description;

    AppTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static AppTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
