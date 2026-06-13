package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum PatientCancelEnum {
    UNKNOWN(0, "未知"),
    NOT_CANCELLED(1, "未取消"),
    CANCELLED(2, "已取消");

    private final Integer value;
    private final String description;

    PatientCancelEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PatientCancelEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isUnknown(Integer value) {
        return UNKNOWN.value.equals(value);
    }

    public static boolean isNotCancelled(Integer value) {
        return NOT_CANCELLED.value.equals(value);
    }

    public static boolean isCancelled(Integer value) {
        return CANCELLED.value.equals(value);
    }

    public Long getLongValue() {
        return Long.parseLong(String.valueOf(this.value));
    }
}
