package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 处方类型
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/12/14
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionTypeEnum {
    UNITE_PARENT_PRESCRIPTION(0, "联合处方"),
    WESTERN_MEDICINE_PRESCRIPTION(1, "西医处方"),
    CHINESE_MEDICINE_PRESCRIPTION(2, "中医处方"),
    HEALTH_AUXILIARY_PRESCRIPTION(3, "健康辅助方"),
    RECOMMENDED_PRESCRIPTION(4, "推荐处方"),
    ;

    private final Integer value;
    private final String description;

    PrescriptionTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PrescriptionTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
