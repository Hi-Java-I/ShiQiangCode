package com.naiterui.ehp.bs.emr.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
public enum HisStrategyTypeEnum {

    CASE(13, "caseHisMedicalRecordStrategy", "病例策略");


    private final Integer operateType;
    private final String beanName;
    private final String desc;

    public static HisStrategyTypeEnum fromType(Integer type) {
        for (HisStrategyTypeEnum value : values()) {
            if (value.getOperateType().equals(type)) {
                return value;
            }
        }
        return null;
    }
}
