package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description 推荐药品类型
 * @since 2024/8/14
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum RecommendPrescriptionBussinessTypeEnum {

    PROTOCOL_PRESCRIPTION(1, "协定方"),
    PROTOCOL_PRESCRIPTION_SELF_COOPERATION(11, "医生自研合作协定方"),
    PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION(12, "科室合作协定方"),
    PROTOCOL_PRESCRIPTION_PLATFORM(13, "平台协定方"),

    RECOMMENDED_PRESCRIPTION(4, "推荐处方"),
    RECOMMENDED_PRESCRIPTION_PLATFORM(41, "平台推荐处方"),
    RECOMMENDED_PRESCRIPTION_DOCTOR(42, "医生自荐推荐处方"),

    HEALTH_PRODUCTS(5, "健康用品"),

    RECOMMEND_PACKAGE(6, "推荐套餐"),

    SINGLE_DRUG(7, "单药品"),

    UNION_USE_DRUG(10, "联合用药"),

    ;

    private final Integer type;
    private final String description;

    public static RecommendPrescriptionBussinessTypeEnum getByType(Integer type) {
        return Arrays.stream(RecommendPrescriptionBussinessTypeEnum.values()).filter(x -> Objects.equals(type, x.getType())).findFirst().orElse(null);
    }


    RecommendPrescriptionBussinessTypeEnum(Integer type, String description) {
        this.type = type;
        this.description = description;
    }

    public Integer getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

}
