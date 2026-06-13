package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 处方来源枚举
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/12/14
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionSourceTypeEnum {

    PLATFORM(1, "平台"),
    DOCTOR(2, "医生"),
    COOPERATION(3, "合作");

    private final Integer value;
    private final String description;

    PrescriptionSourceTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PrescriptionSourceTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到处方来源类型对应的枚举！"));
    }

    public static String getNameByCode(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PrescriptionSourceTypeEnum::getDescription).orElse("未知");
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}
