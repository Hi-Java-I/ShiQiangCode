package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum AdvanceMedicalRecordTypeEnum {

    /**
     * 预病历 or 用药建议
     */
    WESTERN_MEDICINE(1, "西药联合"),
    CHINESE_MEDICINE(2, "配方颗粒"),
    MEDICATION_RECOMMENDATION(3, "用药建议"),
    SCALE_CENTER_ADVANCE_MEDICAL_RECORD(4, "量表测评预病历"),
    PATIENT_CENTER_ADVANCE_MEDICAL_RECORD(5, "患者申请预病历"),
    ;

    private final Integer value;
    private final String description;

    AdvanceMedicalRecordTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
}
