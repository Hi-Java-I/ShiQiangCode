package com.drstrong.health.common.enums;

public enum ClinicalDataStatisticsEnum {

    PARTICIPATE_PATIENT_CNT(1, "参与患者数"),
    EFFECTIVE_MEDICAL_RECORD_CNT(2, "有效病历数"),
    QUESTIONNAIRE_COLLECTION_CNT(3, "问卷收集数"),
    SCAN_PATIENT_CNT(4, "扫码患者数");

    private final Integer code;
    private final String name;

    ClinicalDataStatisticsEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        for (ClinicalDataStatisticsEnum value : ClinicalDataStatisticsEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getName();
            }
        }
        return null;
    }
}
