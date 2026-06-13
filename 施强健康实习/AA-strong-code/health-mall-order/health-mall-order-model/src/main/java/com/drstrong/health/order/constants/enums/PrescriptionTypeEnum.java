package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 处方类型的枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum PrescriptionTypeEnum implements BaseCode<Integer, String> {

    PARENT_PRESCRIPTION_TYPE(0, "联合处方"),
    WESTERN_PRESCRIPTION_TYPE(1, "西药处方"),
    CHINESE_PRESCRIPTION_TYPE(2, "中药处方"),
    AGREEMENT_PRESCRIPTION_TYPE(21, "协定方"),
    HEALTH_TYPE(3, "健康辅助方"),
    CONSULT_FEE_TYPE(4, "问诊费"),
    ;
    private Integer code;

    private String name;

    public static Boolean checkChinesePrescriptionType(Integer code) {
        if (Objects.isNull(code)) {
            return Boolean.FALSE;
        }
        return code.equals(CHINESE_PRESCRIPTION_TYPE.code) || code.equals(AGREEMENT_PRESCRIPTION_TYPE.code);
    }

    public static PrescriptionTypeEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (PrescriptionTypeEnum value : PrescriptionTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

}
