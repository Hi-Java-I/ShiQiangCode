package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/9/5 10:56
 */
@Getter
public enum AddSourceTypeEnum {

    PATIENT(0, "患者"),
    BD(1, "BD"),
    HOSPITAL(2, "合作医院");

    private final Integer code;
    private final String des;

    AddSourceTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static AddSourceTypeEnum getByCode(Integer code) {
        return Arrays.stream(AddSourceTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode()))
                .findFirst().orElse(null);
    }
}
