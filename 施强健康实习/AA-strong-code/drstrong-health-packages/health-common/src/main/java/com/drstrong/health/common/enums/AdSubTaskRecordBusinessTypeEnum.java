package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum AdSubTaskRecordBusinessTypeEnum {
    BD_CURE_RESERVE_ORDER(0, "BD_CURE_RESERVE_ORDER"),
    DA_CURE_RESERVE_ORDER(1, "DA_CURE_RESERVE_ORDER");

    private final Integer value;
    private final String description;

    AdSubTaskRecordBusinessTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(AdSubTaskRecordBusinessTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
