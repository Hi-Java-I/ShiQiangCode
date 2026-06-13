package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 场景有效期类型枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:57 2025/7/31
 * @description ：场景有效期类型枚举
 */
@Getter
@AllArgsConstructor
public enum SceneValidityTypeEnum {

    /**
     * 场景有效期类型枚举
     */
    SECOND_TIME(1, "按秒延时"),
    SPECIAL_STRATEGY(2, "特殊策略");

    private final Integer code;
    private final String desc;
}
