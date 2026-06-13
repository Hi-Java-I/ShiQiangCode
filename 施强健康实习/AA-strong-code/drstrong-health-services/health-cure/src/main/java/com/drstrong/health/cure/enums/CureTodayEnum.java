package com.drstrong.health.cure.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 是否当日的枚举
 * @author xuchenkang
 * @Date 2024/4/10
**/
public enum CureTodayEnum {

    /**
     * 当日
     */
    ON_DAY(0),
    /**
     * 之前
     */
    BEFORE_TODAY(1);

    private Integer value;

    CureTodayEnum(Integer value) {
        this.value = value;
    }

    public static CureTodayEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return this.value;
    }
}
