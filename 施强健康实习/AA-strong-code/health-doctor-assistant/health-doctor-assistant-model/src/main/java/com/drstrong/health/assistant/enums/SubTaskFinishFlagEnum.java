package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 父子待办状态
 */
@Getter
public enum SubTaskFinishFlagEnum {

    AUTO(1, "自动"),
    MANUAL(2, "手动"),
    ;

    private final Integer code;
    private final String description;

    SubTaskFinishFlagEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return this.code;
    }

    public static SubTaskFinishFlagEnum getSubTaskFinishFlagEnumByCode(String code) {
        return Arrays.stream(SubTaskFinishFlagEnum.values())
                .filter(subTaskFinishFlagEnum -> Objects.equals(subTaskFinishFlagEnum.getCode(), code))
                .findFirst().orElse(null);
    }

}
