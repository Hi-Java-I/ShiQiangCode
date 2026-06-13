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
public enum PrescriptionBusinessTypeEnum {
    ORDINARY(0, "普通中西药"),
    PROTOCOL_PRESCRIPTION(1, "协定方"),
    COMMON_PRESCRIPTION(2, "常用方"),
    HEALTH_AUXILIARY_PRESCRIPTION(3, "健康辅助方"),
    RECOMMENDED_PRESCRIPTION(4, "推荐处方"),
    RECOMMENDED_PACKAGE(5, "推荐套餐"),
    ;

    private final Integer value;
    private final String description;

    PrescriptionBusinessTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PrescriptionBusinessTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
