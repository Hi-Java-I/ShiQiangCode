package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 评价业务类型
 *
 */
public enum EvaluationTypeEnum {

    /**
     * 问诊评价
     */
    CONSULT(1),
    ASSISTANT_SERVICE(2);

    private Integer value;

    EvaluationTypeEnum(Integer value) {
        this.value = value;
    }

    public static EvaluationTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return this.value;
    }
}
