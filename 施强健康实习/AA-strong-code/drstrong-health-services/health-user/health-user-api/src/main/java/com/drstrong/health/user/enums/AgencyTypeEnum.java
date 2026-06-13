package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 互联网医院枚举
 * @author zws
 */
@Getter
@AllArgsConstructor
public enum AgencyTypeEnum {

    ALL(0, "桐庐与海南医院"),
    HAINAN(1, "海南施强互联网医院"),
    TONGLU(2, "桐庐施强互联网医院");

    private Integer code;
    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(AgencyTypeEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(AgencyTypeEnum::getName).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static Integer getCodeByName(String agencyName) {
        AgencyTypeEnum agencyEnum = Arrays.stream(AgencyTypeEnum.values())
                .filter(a -> a.getName().equals(agencyName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("互联网医院入参错误"));
        return agencyEnum.getCode();
    }

    public static boolean isHaiNan(Integer code) {
        return Objects.equals(HAINAN.code, code);
    }

    public static boolean isTongLu(Integer code) {
        return Objects.equals(TONGLU.code, code);
    }


}
