package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lx
 * @date 2022/8/18 15:37
 */
@Getter
@AllArgsConstructor
public enum AgreementResultEnum {
    DEFAULT(0, "默认"),
    AGREED(1, "同意"),
    REFUSED(2, "拒绝");

    Integer value;
    String desc;

    public static AgreementResultEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }
}
