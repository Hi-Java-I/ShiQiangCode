package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 提醒业务类型
 *
 */
public enum RemindTypeEnum {

    /**
     * 医助设置问诊提醒
     */
    DA_SET_CONSULT_REMIND(1),
    /**
     * 医生拒诊时，理由为太忙，设置的问诊提醒
     */
    DOCTOR_REJECT_CONSULT_REMIND(2),
    /**
     * 医生收益更新提醒
     */
    DOCTOR_INCOME_REMIND(3);

    private Integer value;

    RemindTypeEnum(Integer value) {
        this.value = value;
    }

    public static RemindTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return this.value;
    }
}
