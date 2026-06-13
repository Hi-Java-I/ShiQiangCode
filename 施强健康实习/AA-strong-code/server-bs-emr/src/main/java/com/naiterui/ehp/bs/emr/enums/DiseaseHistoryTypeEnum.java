package com.naiterui.ehp.bs.emr.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lx
 * @date 2022/4/20 15:05
 */
public enum DiseaseHistoryTypeEnum {

    MEDICAL("medicalHistory","medicalHistoryCustom", "疾病史"),
    FAMILY("familyMedicalHistory", "familyMedicalHistoryCustom", "家族病史"),
    SURGICAL_OPERATION("surgicalOperationHistory", "surgicalOperationHistoryCustom",  "手术和外伤"),
    ALLERGY("allergyHistory", "allergyHistoryCustom", "过敏史");

    private String name;
    private String customName;
    private String title;

    DiseaseHistoryTypeEnum(String name, String customName, String title) {
        this.name = name;
        this.customName = customName;
        this.title = title;
    }

    public String getName() {
        return name;
    }

    public String getCustomName() {
        return customName;
    }

    public String getTitle() {
        return title;
    }

    public static DiseaseHistoryTypeEnum getByName(String name) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getName(), name)).findFirst().orElse(null);
    }

}
