package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/10/15 11:00
 * @ClassName: ScaleCenterStatusEnum
 * @Description : 量表中心模板状态枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterStatusEnum {

    /**
     * 量表中心模板状态枚举
     */
    ENABLE(0, "启用"),

    DISABLE(1, "禁用"),

    ;

    private final Integer value;

    private final String description;
}
