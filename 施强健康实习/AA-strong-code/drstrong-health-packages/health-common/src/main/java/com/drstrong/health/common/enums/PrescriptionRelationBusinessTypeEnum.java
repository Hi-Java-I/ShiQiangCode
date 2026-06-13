package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 处方业务类型
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/12/14
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionRelationBusinessTypeEnum {
    PROTOCOL_PRESCRIPTION(1, "协定方"),
    RECOMMENDED_PRESCRIPTION(4, "推荐处方"),
    HEALTH_PRODUCTS(5, "健康用品"),
    PACKAGE(6, "套餐"),
    SINGLE_DRUG(7, "单药品"),
    UNION_USE_DRUG(10, "联合用药"),
    ;

    private final Integer value;
    private final String description;

    PrescriptionRelationBusinessTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescByVale(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PrescriptionRelationBusinessTypeEnum::getDescription).orElse("未知");
    }

}
