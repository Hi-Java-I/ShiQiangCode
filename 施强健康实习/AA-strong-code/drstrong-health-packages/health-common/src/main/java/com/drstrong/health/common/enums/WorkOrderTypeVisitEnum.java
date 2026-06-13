package com.drstrong.health.common.enums;

import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/03/03/10:02
 */
@Getter
public enum WorkOrderTypeVisitEnum {
    BD(1001, "BD工单");

    private final Integer code;
    private final String description;

    WorkOrderTypeVisitEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static boolean isBDWorkOrder(Integer type) {
        return type != null && type.equals(BD.getCode());
    }
}
