package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 父子代办痕迹标识
 */
@Getter
public enum SubTaskVestigeFlagEnum {

    PRIVATE_CHAT(1, "私聊"),
    VIRTUAL_PHONE(2, "虚拟电话"),
    ;

    private final Integer code;
    private final String description;

    SubTaskVestigeFlagEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return this.code;
    }

    public static SubTaskVestigeFlagEnum getSubTaskVestigeFlagByCode(Integer code) {
        return Arrays.stream(SubTaskVestigeFlagEnum.values())
                .filter(subTaskFinishFlagEnum -> Objects.equals(subTaskFinishFlagEnum.getCode(), code))
                .findFirst().orElse(null);
    }

}
