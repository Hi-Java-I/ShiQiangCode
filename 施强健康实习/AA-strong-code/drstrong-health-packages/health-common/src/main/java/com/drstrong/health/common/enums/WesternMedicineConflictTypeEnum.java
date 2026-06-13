package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 西药冲突类型enum
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:53 2025/9/12
 * @description ：西药冲突类型enum
 */
@Getter
@AllArgsConstructor
public enum WesternMedicineConflictTypeEnum {

    COMPATIBILITY_CONFLICT(1, "配伍禁忌"),
    CHILDREN_CONFLICT(2, "儿童用药禁忌"),
    OLD_CONFLICT(3,"老年人用药禁忌"),
    MALE_CONFLICT(4, "男性用药禁忌"),
    FEMALE_CONFLICT(5, "女性用药禁忌"),
    ;


    private final Integer type;
    private final String desc;
}
