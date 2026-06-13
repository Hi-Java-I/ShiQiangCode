package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/27 14:46
 */
@Getter
@AllArgsConstructor
public enum PrescriptionBusinessTypeEnum {
    COMMON_TYPE(0, "普通处方"),
    AGREEMENT_PRESCRIPTION_TYPE(1, "协定方"),
    ;
    private Integer code;

    private String name;

    public static boolean isCommonType(Integer code) {
        return COMMON_TYPE.code.equals(code);
    }

    public static boolean isAgreementPrescriptionType(Integer code) {
        return AGREEMENT_PRESCRIPTION_TYPE.code.equals(code);
    }
}
