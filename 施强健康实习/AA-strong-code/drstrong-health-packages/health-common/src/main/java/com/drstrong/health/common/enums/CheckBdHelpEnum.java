package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CheckBdHelpEnum {

    /**
     * 直接通过
     */
    DIRECTLY_THROUGH(0, "直接提交"),
    /**
     * 防呆检测
     */
    FOOLPROOF_DETECTION(1, "你近期已发起过健管协助，是否仍然发起"),
    /**
     * 重复检测
     */
    DUPLICATE_DETECTION(2,"你已发起健管协助，建议等待健管处理，是否仍然发起");

    private final Integer value;
    private final String description;

}
