package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/21 11:20
 */
@Getter
@AllArgsConstructor
public enum LinLongCallbackContractEnum {
    AUTHORIZED_AGENCY_AGREEMENT(1, "C-SQDLXY", "授权代理协议"),
    MEDICAL_COOPERATION_AGREEMENT(2, "C-YLHZXY", "医疗合作协议"),
    ;
    private final Integer value;
    private final String strongValue;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(LinLongCallbackContractEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongCallbackContractEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static String getStrongValueByValue(Integer value) {
        return Arrays.stream(LinLongCallbackContractEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongCallbackContractEnum::getStrongValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static Integer getValueByStrongValue(String strongValue) {
        return Arrays.stream(LinLongCallbackContractEnum.values()).filter(x -> Objects.equals(strongValue, x.getStrongValue())).findFirst()
                .map(LinLongCallbackContractEnum::getValue).orElse(null);
    }
}
