package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description 推荐药品排序类型
 * @since 2024/8/14
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum RecommendPrescriptionSortTypeEnum {

    HABITUAL_MEDICATION_COMBINATION_PRESCRIPTION(-2, 1, "联合习惯用药推荐方"),

    SPECIALIST_PROJECT_COMBINATION_PRESCRIPTION(-1, 1, "专科医生项目推荐方"),

    PROJECT_COMBINATION_PRESCRIPTION(0, 1, "项目推荐方"),

    PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P(1, 1, "自研合作协定方关联推荐药品(套餐/推荐处方/单药品/健康用品)"),

    PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P(2, 1, "科室合作协定方关联推荐药品(套餐/推荐处方/单药品/健康用品)"),

    PROTOCOL_PRESCRIPTION_P_AND_OTHER(3, 1, "平台协定方关联推荐药品(套餐/推荐处方/单药品/健康用品)"),

    PROTOCOL_PRESCRIPTION_SELF_COOPERATION(4, 1, "医生自研合作协定方(无关联)"),

    PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION(5, 1, "科室合作协定方(无关联)"),

    OTHERS(6, -1, "单个推荐药品(推荐套餐/推荐处方/平台协定方/健康用品)"),

    RECOMMEND_PRESCRIPTION_PLATFORM_AND_DOCTOR(7, 4, "平台推荐处方关联医生"),

    RECOMMEND_PRESCRIPTION_PLATFORM(8, 4, "平台推荐处方未关联医生"),

    RECOMMENDED_PRESCRIPTION_DOCTOR(9, 4, "医生自荐推荐处方"),

    PROTOCOL_PRESCRIPTION_PART_ONE(999, 1, "1号方"),

    ;

    private final Integer type;

    /**
     * @See RecommendPrescriptionBussinessTypeEnum
     */
    private final Integer bussinessType;

    private final String description;

    public static RecommendPrescriptionSortTypeEnum getByType(Integer type) {
        return Arrays.stream(RecommendPrescriptionSortTypeEnum.values()).filter(x -> Objects.equals(type, x.getType())).findFirst().orElse(null);
    }

    RecommendPrescriptionSortTypeEnum(Integer type, Integer bussinessType, String description) {
        this.type = type;
        this.bussinessType = bussinessType;
        this.description = description;
    }

    public Integer getType() {
        return type;
    }

    public Integer getBussinessType() {
        return bussinessType;
    }

    public String getDescription() {
        return description;
    }

}
