package com.drstrong.health.third.party.model.supplier.zb.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/12 20:03
 */
@Getter
@AllArgsConstructor
public enum ZbEnum {
    HAI_NAN(1, "海南"),
    TONG_LU(2, "桐庐"),
    GSP(3, "GSP"),;
    private final Integer value;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ZbEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(ZbEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static boolean isHainan(Integer zbType) {
        return HAI_NAN.getValue().equals(zbType);
    }

    public static boolean isTongLu(Integer zbType) {
        return TONG_LU.getValue().equals(zbType);
    }

    public static boolean isGSP(Integer zbType) {
        return GSP.getValue().equals(zbType);
    }
}