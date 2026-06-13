package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description 推荐药品自定义配置枚举类
 * @since 2024/8/23
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum RecommendPrescriptionCustomConfigTypeEnum {

    RECOMMENDED_PRESCRIPTION_TYPE(1, "开方推荐列表排序配置类型"),
    IMPORT_PRESCRIPTION_TYPE(2, "导入推荐列表排序配置类型"),
    MEDICINE_RECOMMENDED_TYPE(3, "药品推荐配置");

    private final Integer type;
    private final String description;

    public static RecommendPrescriptionCustomConfigTypeEnum getByType(Integer type) {
        return Arrays.stream(RecommendPrescriptionCustomConfigTypeEnum.values()).filter(x -> Objects.equals(type, x.getType())).findFirst().orElse(null);
    }

    RecommendPrescriptionCustomConfigTypeEnum(Integer type, String description) {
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
