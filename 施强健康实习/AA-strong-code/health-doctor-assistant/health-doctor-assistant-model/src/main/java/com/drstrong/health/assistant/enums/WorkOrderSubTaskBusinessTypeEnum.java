package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @ClassName WorkOrderSubTaskBusinessTypeEnum
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/30 16:28
 */
@Getter
public enum WorkOrderSubTaskBusinessTypeEnum {
    DOCTOR_BUSINESS_TYPE(1, "医生子工单"),
    PATIENT_BUSINESS_TYPE(2, "患者子工单"),
    ;

    private final Integer code;
    private final String description;

    WorkOrderSubTaskBusinessTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return this.code;
    }

    public static WorkOrderSubTaskBusinessTypeEnum getSubTaskBusinessTypeEnumByType(Integer code) {
        return Arrays.stream(WorkOrderSubTaskBusinessTypeEnum.values())
                .filter(WorkOrderSubTaskBusinessTypeEnum -> Objects.equals(WorkOrderSubTaskBusinessTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
