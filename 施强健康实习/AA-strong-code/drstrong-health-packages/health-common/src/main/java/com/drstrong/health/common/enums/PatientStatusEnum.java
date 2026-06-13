package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum PatientStatusEnum {
    NO(0, "未认证"),
    YES(1, "已认证");

    private final Integer value;
    private final String description;

    PatientStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PatientStatusEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
