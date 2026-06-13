package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum StagingStatusEnum {
    STAGING(0, "暂存中"),
    STORED(1, "已落库"),
    VOIDED(2, "已作废");

    private final Integer value;
    private final String description;

    StagingStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static StagingStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
