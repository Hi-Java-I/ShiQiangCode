package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author aliangstory
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum AppointRegisterDateTypeEnum {

    NO_SETTING(0,"未设置"),
    MORNING(1,"上午"),
    AFTERNOON(2,"下午");

    private Integer code;
    private String desc;

    public static AppointRegisterDateTypeEnum getByCode(Integer code) {
        return Arrays.stream(AppointRegisterDateTypeEnum.values()).filter(dateTypeEnum -> Objects.equals(dateTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
