package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/9/17 10:10
 * @ClassName: ScaleCategoryStatusEnum
 * @Description : 量表分类状态
 */
@AllArgsConstructor
@Getter
public enum ScaleCategoryStatusEnum {

    /**
     * 量表分类状态
     */

    ENABLE(0, "启用"),

    DISABLE(1, "禁用")

    ;

    private final Integer code;

    private final String message;
}
