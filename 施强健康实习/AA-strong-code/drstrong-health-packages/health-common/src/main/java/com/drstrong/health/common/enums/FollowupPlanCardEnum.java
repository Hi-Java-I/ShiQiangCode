package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum FollowupPlanCardEnum {

    NOT_PUSH(0, "未推送"),
    IS_PUSHED(1, "已推送"),
    UN_PUSH(2, "取消推送"),
    IS_RATED(3,"已评价");

    private Integer value;

    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(FollowupPlanCardEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }
}
