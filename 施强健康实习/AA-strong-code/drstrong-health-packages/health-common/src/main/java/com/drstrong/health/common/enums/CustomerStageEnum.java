package com.drstrong.health.common.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@Getter
public enum CustomerStageEnum {
    ZERO_STAGE(0, "0阶段"),
    ONE_STAGE(1, "1阶段"),
    TWO_STAGE(2, "2阶段"),
    THREE_STAGE(3, "3阶段"),
    FOUR_STAGE(4, "4阶段"),
    FIVE_STAGE(5, "5阶段"),
    SIX_STAGE(6, "6阶段");
    private final Integer code;
    private final String description;

    CustomerStageEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CustomerStageEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new BusinessException("没有找到对应的枚举！"));
    }
}
