package com.naiterui.ehp.bs.patient.enums;

/**
 * @author: zkp
 * @date: 2021/9/23
 */
public enum RegisterSourceTypeEnum {

    WECHAT(1, "微信"),
    USER_CENTER(2, "用户中心");


    private final Integer value;
    private final String description;


    private RegisterSourceTypeEnum(Integer value, String description) {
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

