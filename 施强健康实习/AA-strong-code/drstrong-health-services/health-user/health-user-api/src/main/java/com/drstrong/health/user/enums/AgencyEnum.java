package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 互联网医院枚举
 */
@Getter
@AllArgsConstructor
public enum AgencyEnum {

    ALL(0, "桐庐与海南医院"),
    HAINAN(1, "海南医院"),
    TONGLU(2, "桐庐医院");

    private Integer code;
    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(AgencyEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(AgencyEnum::getName).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


    public static boolean isHaiNan(Integer code) {
        return Objects.equals(HAINAN.code, code);
    }

    public static boolean isTongLu(Integer code) {
        return Objects.equals(TONGLU.code, code);
    }


}
