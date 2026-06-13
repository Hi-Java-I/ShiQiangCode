package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum DiagnosisRuleEnum {



    RECOMMEND_PRESCRIPTION(1, "推荐处方套餐"),
    DIAGNOSIS(2, "诊断"),
    DRUG(3, "药品");

    private final Integer value;

    private final String description;

    DiagnosisRuleEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer projectStatus) {
        for (DiagnosisRuleEnum statusEnum : DiagnosisRuleEnum.values()) {
            if (statusEnum.getValue().equals(projectStatus)) {
                return statusEnum.getDescription();
            }
        }
        return null;
    }
}
