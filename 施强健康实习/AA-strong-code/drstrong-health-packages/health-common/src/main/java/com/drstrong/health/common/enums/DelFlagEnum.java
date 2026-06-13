package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum DelFlagEnum {
    NO(0, "否"),
    YES(1, "是");

    private final Integer value;
    private final String description;

    DelFlagEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DelFlagEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static boolean isYes(Integer value) {
        return Objects.equals(YES.getValue(), value);
    }

}
