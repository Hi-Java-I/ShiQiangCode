package com.drstrong.health.common.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/5/14 9:56
 * @ClassName: AirPharmacySearchEnum
 * @Description : 空中药房/智能处方搜索类型枚举
 */
@AllArgsConstructor
@Getter
public enum AirPharmacySearchEnum {

    /**
     * 空中药房/智能处方搜索类型枚举
     */
    DIAGNOSIS_OR_CHINESE_DIAGNOSIS(1, "诊断/证型"),

    MEDICINE_OR_PRESCRIPTION(2, "中西药品/健康用品/协定方"),

    OTHER(3, "其他"),

    ;

    private final Integer value;

    private final String description;

    /**
     * 根据搜索类型和药品类型值，返回排序优先级
     */
    public static int getSortPriority(Integer searchType, Integer medicineType) {
        if (DIAGNOSIS_OR_CHINESE_DIAGNOSIS.getValue().equals(searchType)) {
            // 诊断/证型
            if (isCombinationType(medicineType)) {
                return 3;
            }
            if (isMedicineType(medicineType)) {
                return 2;
            }
            if (isCommonType(medicineType)) {
                return 1;
            }
        } else if (MEDICINE_OR_PRESCRIPTION.getValue().equals(searchType)) {
            // 中西药品/健康用品/协定方
            if (isMedicineType(medicineType)) {
                return 3;
            }
            if (isCommonType(medicineType)) {
                return 2;
            }
            if (isCombinationType(medicineType)) {
                return 1;
            }
        }
        return 0;
    }

    /**
     * 判断是否为药品类（中西药品、健康用品、协定方）
     */
    private static boolean isMedicineType(Integer medicineTypeValue) {
        return ObjectUtil.equals(AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue(), medicineTypeValue)
                || ObjectUtil.equals(AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue(), medicineTypeValue)
                || ObjectUtil.equals(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), medicineTypeValue);
    }

    /**
     * 判断是否为推荐方
     */
    private static boolean isCombinationType(Integer medicineTypeValue) {
        return ObjectUtil.equals(AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue(), medicineTypeValue);
    }

    /**
     * 判断是否为常用方
     */
    private static boolean isCommonType(Integer medicineTypeValue) {
        return ObjectUtil.equals(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue(), medicineTypeValue);
    }
}
