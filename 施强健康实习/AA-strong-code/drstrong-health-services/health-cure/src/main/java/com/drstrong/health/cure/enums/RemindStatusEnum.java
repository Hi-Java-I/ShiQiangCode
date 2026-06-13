package com.drstrong.health.cure.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 提醒类型
 *
 */
public enum RemindStatusEnum {

    /**
     * 待提醒
     */
    TO_BE_REMIND(0),
    /**
     * 已提醒
     */
    HAVE_REMINDED(1),
    /**
     * 取消提醒
     */
    CANCEL_REMIND(2);

    private Integer value;

    RemindStatusEnum(Integer value) {
        this.value = value;
    }

    public static RemindStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return this.value;
    }
}
