package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

/**
 * 扫码奖励状态
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/11/18
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ScanCodeRewardStateEnum {
    TO_BE_DETERMINED(0, "未奖励"),
    NO_REWARD(1, "无奖励"),
    FIRST_REWARD(2, "首次奖励"),
    NOT_FIRST_REWARD(3, "非首次奖励"),
    ;

    private final Integer value;
    private final String description;

    ScanCodeRewardStateEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
    public static ScanCodeRewardStateEnum getByValue(Integer value) {
        for (ScanCodeRewardStateEnum item : values()) {
            if (item.getValue().equals(value)) {
                return item;
            }
        }
        return null;
    }
}
