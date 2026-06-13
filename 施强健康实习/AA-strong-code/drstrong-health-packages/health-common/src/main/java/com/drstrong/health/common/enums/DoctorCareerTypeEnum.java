package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/3/11 17:49
 * @ClassName: DoctorCareerTypeEnum
 * @Description : 医生职业类型枚举
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum DoctorCareerTypeEnum {

    /**
     * 医生
     */
    DOCTOR(1, "医生"),
    /**
     * 心理咨询师
     */
    PSYCHOLOGICAL_COUNSELOR(2, "心理咨询师"),
    /**
     * 健康管理师
     */
    HEALTH_MANAGEMENT_PROFESSIONAL(3, "健康管理师"),
    ;

    private final Integer value;
    private final String description;

    DoctorCareerTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static List<DoctorCareerTypeEnum> getAll() {
        return Arrays.asList(DoctorCareerTypeEnum.values());
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DoctorCareerTypeEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
