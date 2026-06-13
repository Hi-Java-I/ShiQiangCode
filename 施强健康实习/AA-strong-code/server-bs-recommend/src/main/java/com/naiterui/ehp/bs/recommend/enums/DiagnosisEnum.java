package com.naiterui.ehp.bs.recommend.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * 诊断枚举
 *
 * @author liuqiuyi
 * @date 2023/5/17 15:02
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum DiagnosisEnum {
    /**
     *
     */
    CHINESE_DIAGNOSIS_OLD(0, 0, "老的中医诊断"),

    WESTERN_DIAGNOSIS_OLD(1, 0, "老的西医诊断"),

    WESTERN_DIAGNOSIS_ICD10(1, 1, "西医ICD-10诊断"),
    ;

    /**
     * 诊断类型 0-中医诊断  1-西医诊断
     */
    private Integer diagnosisType;
    /**
     * 数据版本号 0-老的诊断版本    1-标准的ICD10诊断
     */
    private Integer dataVersion;
    /**
     * 数据版本号描述
     */
    private String dataVersionName;

    /**
     * 校验诊断类型是否存在
     *
     * @author liuqiuyi
     * @date 2023/5/17 15:27
     */
    public static Boolean checkDiagnosisTypeIsExist(Integer diagnosisType) {
        return Stream.of(DiagnosisEnum.values()).anyMatch(diagnosisEnum -> Objects.equals(diagnosisEnum.getDiagnosisType(), diagnosisType));
    }

    /**
     * 校验诊断版本是否存在
     *
     * @author liuqiuyi
     * @date 2023/5/17 15:27
     */
    public static Boolean checkDataVersionIsExist(Integer dataVersion) {
        return Stream.of(DiagnosisEnum.values()).anyMatch(diagnosisEnum -> Objects.equals(diagnosisEnum.getDataVersion(), dataVersion));
    }
}
