package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 父子待办状态
 */
@Getter
public enum SubTaskStatusEnum {

    NOT_STR(0, "未完成"),
    DOING_STR(1, "处理中"),
    FINISHED_STR(2, "已完成"),
    NO_EFFECT_STR(3, "已失效"),
    ;

    private final Integer code;
    private final String description;

    SubTaskStatusEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return this.code;
    }

    public static SubTaskStatusEnum getSubTaskStatusEnumByCode(String code) {
        return Arrays.stream(SubTaskStatusEnum.values())
                .filter(subTaskStatusEnum -> Objects.equals(subTaskStatusEnum.getCode(), code))
                .findFirst().orElse(null);
    }

    public static SubTaskStatusEnum getByCode(Integer code) {
        return Arrays.stream(SubTaskStatusEnum.values())
                .filter(item -> item.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public static boolean isFinished(Integer code) {
        return Objects.equals(FINISHED_STR.code, code) || Objects.equals(NO_EFFECT_STR.code, code);
    }


}
