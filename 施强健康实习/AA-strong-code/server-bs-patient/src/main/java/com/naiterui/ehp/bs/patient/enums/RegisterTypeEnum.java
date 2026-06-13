package com.naiterui.ehp.bs.patient.enums;

/**
 * @author: zkp
 * @date: 2021/9/23
 */
public enum RegisterTypeEnum {

    WECHAT(1, "微信"),
    SCAN(2, "扫码");


    private final Integer value;
    private final String description;


    private RegisterTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}

