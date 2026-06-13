package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;


@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum MatchRecommendBestEnum {

    PATIENT_THE_CHEAPEST(1, "患者价格最优"),
    DOCTOR_HIGHEST_COMMISSION(2, "医生提成最高");

    private Integer type;
    private String desc;

    public static MatchRecommendBestEnum getByValue(Integer type) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getType(), type)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

}
