package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/6/9 16:31
 * @ClassName: AdvanceMedicalRecordInformationStateEnum
 * @Description : 用药建议完善信息枚举
 */
@AllArgsConstructor
@Getter
public enum AdvanceMedicalRecordInformationStateEnum {

    /**
     * 用药建议完善信息枚举 0：未完善 1：已完善
     */
    IMPERFECT(0, "未完善"),

    COMPLETED(1, "已完善"),

    ;

    private final Integer value;

    private final String description;
}
