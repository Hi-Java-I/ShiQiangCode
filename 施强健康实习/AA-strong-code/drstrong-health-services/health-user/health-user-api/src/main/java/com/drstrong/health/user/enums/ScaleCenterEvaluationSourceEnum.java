package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/10/23 13:48
 * @ClassName: ScaleCenterEvaluationSourceEnum
 * @Description : 量表中心测评来源枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterEvaluationSourceEnum {


    /**
     * 量表中心测评来源枚举
     */

    INITIAL_POP_UP_GUIDANCE(1, "初次弹窗引导测评"),

    EVERYONE_TESTING(2, "大家都在测"),

    CURATED_FOR_YOU(3, "为你精选"),

    THEME(4, "主题"),

    ;

    private final Integer code;

    private final String message;
}
