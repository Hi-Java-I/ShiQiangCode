package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 疗效反馈结果枚举
 * @Author: zsy
 * @Date: 2024/11/6 15:39
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum FlowFeedbackResultEnum {

    NOT_FILL_IN(0, "未填写"),
    FLOW_RESULT_DURING_MEDICATION(100, "用药中"),
    FLOW_RESULT_CURE(2, "治愈"),
    FLOW_RESULT_LOSS_TO_FOLLOW_UP(3, "失访"),
    FLOW_RESULT_INVALID(4, "无效"),
    FLOW_RESULT_EFFECTIVE(5, "有效"),
    ;

    private Integer code;

    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(FlowFeedbackResultEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }

    public static FlowFeedbackResultEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}