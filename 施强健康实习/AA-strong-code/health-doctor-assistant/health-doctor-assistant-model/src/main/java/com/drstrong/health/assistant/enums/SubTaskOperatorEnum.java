package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 父子代办痕迹标识
 */
@Getter
public enum SubTaskOperatorEnum {

    CONFIRM_AWARENESS(0, "已确认"),
    CONFIRM_FOLLOWUP_TIME(1, "已修改"),
    //无法联系/触达
    CONFIRM_UNCONTACT(2, "无法触达"),
    // 确认患者已复诊
    CONFIRM_REVISITED(3, "确认已复诊")
    ;

    private final Integer code;
    private final String description;

    SubTaskOperatorEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return this.code;
    }

    public static SubTaskOperatorEnum getSubTaskOperatorByCode(Integer code) {
        return Arrays.stream(SubTaskOperatorEnum.values())
                .filter(subTaskFinishFlagEnum -> Objects.equals(subTaskFinishFlagEnum.getCode(), code))
                .findFirst().orElse(null);
    }

}
