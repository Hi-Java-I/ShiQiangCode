package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 逻辑是否枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:27 2025/7/31
 * @description ：逻辑是否枚举
 */
@Getter
@AllArgsConstructor
public enum YesOrNoEnum {

    /**
     * 逻辑是否枚举
     */
    YES(1, "是"),
    NO(0, "否");

    private final Integer code;
    private final String desc;
}
