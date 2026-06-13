package com.drstrong.health.common.enums;

import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/03/03/9:41
 */
@Getter
public enum ConditionStatusEnum {
    UNCONFIRMED_ORDER_NOT_GENERATED("未确认,工单未生成"),
    CONFIRMED_PATIENT_NOTIFIED("已确认,确认患者已知晓"),
    CONFIRMED_PATIENT_RETURNED("已确认,确认患者已复诊"),
    UNCONFIRMED_CANNOT_CONTACT("未确认,无法联系患者"),
    UNCONFIRMED_ORDER_INVALID("未确认,工单已失效"),
    UNCONFIRMED_ORDER_NOT_PROCESSED("未确认,工单未处理"),
    UNCONFIRMED_ORDER_PROCESSING("未确认,工单处理中");

    private final String status;

    ConditionStatusEnum(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}

