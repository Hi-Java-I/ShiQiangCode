package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/5/29 9:42
 * @ClassName: UnionPrescriptionInnerEnum
 * @Description : 联合处方内部类型
 */
@AllArgsConstructor
@Getter
public enum UnionPrescriptionInnerEnum {

    /**
     * 联合处方内部类型，1治疗方案，2用药建议
     */
    OTHER(0, "其他"),

    TREATMENT_PLAN(1, "治疗方案"),

    MEDICATION_RECOMMENDATION(2, "用药建议"),

    ;

    private final Integer code;

    private final String description;
}
