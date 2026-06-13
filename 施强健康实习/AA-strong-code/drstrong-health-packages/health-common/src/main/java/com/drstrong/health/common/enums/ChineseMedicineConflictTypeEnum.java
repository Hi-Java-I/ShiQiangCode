package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 中药冲突类型enum
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:15 2025/9/11
 * @description ：中药冲突类型enum
 */
@Getter
@AllArgsConstructor
public enum ChineseMedicineConflictTypeEnum {

    OPPOSITE(1, "相反"),
    INCOMPATIBILITY(2, "相畏"),
    ;

    private final Integer type;
    private final String description;
}
