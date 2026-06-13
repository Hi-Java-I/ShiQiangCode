package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/5/8 16:44
 * @ClassName: CombinationPrescriptionCategoryEnum
 * @Description : 组合方分类枚举
 */
@AllArgsConstructor
@Getter
public enum CombinationPrescriptionCategoryEnum {

    /**
     * 组合方分类枚举
     */
    ALL_DEPARTMENT(1, "所有科室"),

    ALL_DIAGNOSIS(2, "所有常用诊断"),

    DEPARTMENT_ASSOCIATED_OTHER_DEPARTMENT(3, "科室关联其他科室"),

    DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS(4, "科室关联常用诊断"),

    ALL_CHINESE_DIAGNOSIS(5, "所有常用证型"),

    DEPARTMENT_ASSOCIATED_CHINESE_DIAGNOSIS(6, "科室关联常用证型"),

    ;

    private Integer code;

    private String description;
}
