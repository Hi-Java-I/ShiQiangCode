package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/1/14 17:11
 * @ClassName: BuildStatusEnum
 * @Description : 手动 / 自动 创建
 */
@AllArgsConstructor
@Getter
public enum BuildStatusEnum {

    MANUAL_OPERATION(1, "手动"),

    AUTOMATIC_OPERATION(2, "自动"),

    ;

    private final Integer value;

    private final String description;
}
