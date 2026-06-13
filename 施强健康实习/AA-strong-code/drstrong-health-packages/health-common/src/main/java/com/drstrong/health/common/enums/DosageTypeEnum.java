package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum DosageTypeEnum {

    DISPENSING_GRANULES(1, "配方颗粒"),
    PILLS(2, "丸剂"),
    PULVIS(3, "粉剂");

    private Integer type;
    private String name;

    public static String getNameByType(Integer type) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getType(), type)).findFirst()
                .map(DosageTypeEnum::getName).orElse("未知");
    }
}
