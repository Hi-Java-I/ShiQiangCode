package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 场景有效期特殊策略枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:18 2025/8/4
 * @description ：场景有效期特殊策略枚举
 */
@Getter
@AllArgsConstructor
public enum SceneValidityEnum {

    /**
     * 场景有效期特殊策略枚举
     */
    SECOND_DAY_END("secondDayEnd", "第二天结束");

    private String name;
    private String desc;
}
