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
public enum RpMatchTypeEnum {

    RECOMMENDED_PRESCRIPTION(1, "推荐处方"),
    XD_PRESCRIPTION(2, "协定方"),
    PACKAGE(3, "套餐"),
    SINGLE_DRUG(4, "单药品"),
    HEALTH_PRODUCTS(5, "健康用品");

    private Integer type;
    private String desc;

    public static RpMatchTypeEnum getByValue(Integer type) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getType(), type)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

}
