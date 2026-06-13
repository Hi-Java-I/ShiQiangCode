package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

/**
 * @author huangpeng
 * @description 医生端空中药房药品类型
 * @since 2024/10/24
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum AirPharmacyMedicineTypeEnum {

    /**
     * 医生端空中药房药品类型
     */
    CHINESE_AND_WESTERN_MEDICINE(1, "中西药品"),
    HEALTH_MEDICINE(4, "健康药品"),
    PROTOCOL_PRESCRIPTION(7, "协定方"),
    RECOMMENDED_PRESCRIPTION(8, "推荐处方"),
    COMMON_PRESCRIPTION(9, "常用方"),
    SIMILAR_MEDICINE(10,"相似药品"),
    COMBINATION_PRESCRIPTION(11, "推荐方"),
    ;

    private final Integer value;

    private final String description;

    AirPharmacyMedicineTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
}
