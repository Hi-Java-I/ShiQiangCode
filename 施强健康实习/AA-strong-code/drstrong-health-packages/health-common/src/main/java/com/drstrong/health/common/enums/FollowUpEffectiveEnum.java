package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/02/18/9:25
 */
@Getter
@AllArgsConstructor
public enum FollowUpEffectiveEnum {
    FOLLOW_UP_Prescription(1,"复诊且开方"),
    Follow_UP_Without_Prescription(2,"复诊无开方"),
    EFFECTIVE_Visit(3, "有效复诊"),
    Invalid_Visit(4, "无效复诊"),
    ;

    private final Integer code;
    private final String des;
}