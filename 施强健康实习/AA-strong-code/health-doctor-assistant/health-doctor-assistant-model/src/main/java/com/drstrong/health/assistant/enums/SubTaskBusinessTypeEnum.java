package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 父子代办 业务类型
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Getter
public enum SubTaskBusinessTypeEnum {

    BD_CURE_RESERVE_ORDER("BD_CURE_RESERVE_ORDER", "BD复诊预约待办"),
    DA_CURE_RESERVE_ORDER("DA_CURE_RESERVE_ORDER", "健管复诊预约待办"),
    ;

    private final String code;
    private final String description;

    SubTaskBusinessTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return this.code;
    }

    public static SubTaskBusinessTypeEnum getSubTaskBusinessTypeEnumByType(String code) {
        return Arrays.stream(SubTaskBusinessTypeEnum.values())
                .filter(subTaskBusinessTypeEnum -> Objects.equals(subTaskBusinessTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
