package com.drstrong.health.cure.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 拒诊类型
 *
 */
public enum RejectTypeEnum {

    /**
     * 太忙没时间
     */
    TOO_BUSY(1),
    /**
     * 其他原因
     */
    OTHER(2);

    private Integer value;

    RejectTypeEnum(Integer value) {
        this.value = value;
    }

    public static RejectTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return this.value;
    }
}
