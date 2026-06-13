package com.drstrong.health.assistant.enums;


import lombok.Data;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum DoctorListEnum {

    BLACK_LIST(0,"黑名单"),
    WHITE_LIST(1,"白名单");



    private final Integer value;
    private final String description;

    DoctorListEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ShiftStatusEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(ShiftStatusEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

}
