package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @Author Zan
 * @Create 2024/12/31 17:27
 * @ClassName: CombinationPrescriptionTypeEnum
 * @Description : 组合方类型枚举
 */
@AllArgsConstructor
@Getter
public enum CombinationPrescriptionTypeEnum {

    PROTOCOL_PRESCRIPTION(1, "协定方"),

    HEALTH_MEDICINE(5, "健康用品"),

    CHINESE_AND_WESTERN_MEDICINE(7, "中西药品"),

    UNION_USE_DRUG(10, "联合用药");

    private Integer code;

    private String description;

    public static CombinationPrescriptionTypeEnum convertToCombinationPrescriptionTypeEnum(Integer productTypeCode) {
        if (productTypeCode == null) {
            return null; // 传入的枚举为空，直接返回null
        }
        switch (productTypeCode) {
            case 1: // 产品类型是西药
            case 5: // 产品类型是中药
                return CombinationPrescriptionTypeEnum.CHINESE_AND_WESTERN_MEDICINE;
            case 4: // 产品类型是健康用品
                return CombinationPrescriptionTypeEnum.HEALTH_MEDICINE;
            case 7:
                return CombinationPrescriptionTypeEnum.PROTOCOL_PRESCRIPTION;
            default:
                return null; // 其他类型没有符合规则，返回null
        }
    }

    public static CombinationPrescriptionTypeEnum getCombinationPrescriptionTypeEnum(Integer code) {
        return Stream.of(CombinationPrescriptionTypeEnum.values())
                .filter(combinationPrescriptionTypeEnum -> Objects.equals(combinationPrescriptionTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }

    public static String getDescriptionByCode(Integer code) {
        return Stream.of(CombinationPrescriptionTypeEnum.values())
                .filter(combinationPrescriptionTypeEnum -> Objects.equals(combinationPrescriptionTypeEnum.getCode(), code))
                .map(CombinationPrescriptionTypeEnum::getDescription)
                .findFirst().orElse(null);
    }


    // 根据传入的字符串解析并返回对应的枚举 code
    public static Integer getCodeFromString(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null; // 返回 null 或者其他合适的值
        }

        // 尝试先解析数字
        try {
            // 根据数字返回枚举
            for (CombinationPrescriptionTypeEnum type : CombinationPrescriptionTypeEnum.values()) {
                if (input.trim().contains(type.getCode().toString())) {
                    return type.getCode();
                }
            }
        } catch (NumberFormatException e) {
            // 如果不能解析为数字，继续判断描述
            for (CombinationPrescriptionTypeEnum type : CombinationPrescriptionTypeEnum.values()) {
                if (input.trim().contains(type.getDescription())) {
                    return type.getCode();
                }
            }
        }

        return null; // 返回 null 或者其他合适的值，表示没有找到匹配的枚举
    }
}
