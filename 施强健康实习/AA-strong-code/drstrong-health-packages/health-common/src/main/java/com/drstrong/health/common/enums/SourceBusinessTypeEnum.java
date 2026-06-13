package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/03/20/14:04
 */
@Getter
@AllArgsConstructor
public enum SourceBusinessTypeEnum {
    ONLINE_PRESCRIPTION(2,"线上处方"),
    NOW_OUTPATIENT(1,"线下门诊");
    private Integer code;
    private String name;
}
