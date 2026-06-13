package com.naiterui.ehp.bs.emr.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lx
 * @date 2022/4/20 15:05
 */
public enum DiseaseEnum {
    EMPTY(0, "无"),
    HYPERTENSION(1, "高血压"),
    DIABETES(2, "糖尿病"),
    HEART_DISEASE(3, "心脏病"),
    ALLERGIC_DISEASES(4, "过敏性疾病"),
    ASTHMA(5,"哮喘"),
    CORONARY_HEART_DISEASE(6,"冠心病"),
    HEPATITIS_B(7,"乙肝"),
    EPILEPSY(8,"癫痫"),
    TUMOUR(9,"肿瘤"),
    CEREBROVASCULAR(10,"脑血管病"),
    LEUCODERMA(11,"白癜风"),
    CHRONIC_NEPHROSIS (12,"慢性肾病"),
    CEREBRAL_INFARCTION(13,"脑梗"),
    SHORTSIGHTEDNESS(14,"近视"),
    HEPATITIS(15, "肝炎");

    private Integer value;
    private String desc;

    DiseaseEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static DiseaseEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static List<String> getAllMedicalDesc() {
        return getMedicalEnum().stream().map(DiseaseEnum::getDesc).collect(Collectors.toList());
    }

    public static List<String> getAllFamilyMedicalDesc() {
        return getFamilyMedicalEnum().stream().map(DiseaseEnum::getDesc).collect(Collectors.toList());
    }

    public static String getAllMedicalDescString() {
        return getMedicalEnum().stream().map(DiseaseEnum::getDesc).collect(Collectors.joining(","));
    }

    public static String getAllFamilyMedicalDescString() {
        return getFamilyMedicalEnum().stream().map(DiseaseEnum::getDesc).collect(Collectors.joining(","));
    }

    public static List<DiseaseEnum> getMedicalEnum() {
        return Arrays.asList(EMPTY, HYPERTENSION,DIABETES,HEART_DISEASE,ALLERGIC_DISEASES,ASTHMA,
                CORONARY_HEART_DISEASE,HEPATITIS_B,EPILEPSY,TUMOUR,CEREBROVASCULAR,LEUCODERMA,CHRONIC_NEPHROSIS);
    }

    public static List<DiseaseEnum> getFamilyMedicalEnum() {
        return Arrays.asList(EMPTY, HYPERTENSION,DIABETES,HEART_DISEASE,CEREBRAL_INFARCTION,EPILEPSY,
                ASTHMA,CORONARY_HEART_DISEASE,ALLERGIC_DISEASES,LEUCODERMA,SHORTSIGHTEDNESS,HEPATITIS);
    }


}
