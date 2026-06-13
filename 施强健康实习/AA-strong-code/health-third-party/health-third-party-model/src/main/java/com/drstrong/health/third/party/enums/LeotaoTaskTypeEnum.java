package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/12 15:25
 */
@Getter
@AllArgsConstructor
public enum LeotaoTaskTypeEnum {
    TODO(1, "待办"),
    SCHEDULE(2, "日程");

    private final Integer value;
    private final String description;

    public static String getDescriptionByValue(String value) {
        return Arrays.stream(LeotaoTaskTypeEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LeotaoTaskTypeEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
