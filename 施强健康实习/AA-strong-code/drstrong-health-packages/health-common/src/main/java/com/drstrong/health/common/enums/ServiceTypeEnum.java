package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ServiceTypeEnum {

    OFFLINE_RESERVATION(1, "线下预约"),
    FURTHER_DIAGNOSIS_AND_PURCHASE(2, "复诊复购"),
    PATIENT_CARE(3, "患者关怀");

    private Integer code;
    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(ServiceTypeEnum::getName).orElse("未知");
    }
}
