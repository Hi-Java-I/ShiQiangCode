package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum SendTimeTypeEnum {
    JOIN_GROUP(1, "入组后"),
    First(2, "首次签收药品后"),
    BUG(3, "处方购买"),
    ADD(4, "补充诊疗记录");

    private final Integer value;
    private final String description;

    SendTimeTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static SendTimeTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


}
