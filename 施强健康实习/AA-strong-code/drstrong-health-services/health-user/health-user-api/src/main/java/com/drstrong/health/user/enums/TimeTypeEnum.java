package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum TimeTypeEnum {
    DAT(1, "天"),
    WEEK(2, "周"),
    MOUNTH(3, "月");

    private final Integer value;
    private final String description;

    TimeTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static TimeTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


}
