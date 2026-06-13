package com.drstrong.health.common.enums;

import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/03/03/9:43
 */
@Getter
public enum BusinessTypeEnum {
    DA_CURE_RESERVE_ORDER("DA_CURE_RESERVE_ORDER"),
    BD_CURE_RESERVE_ORDER("BD_CURE_RESERVE_ORDER");

    private final String type;

    BusinessTypeEnum(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    // 判断传入的业务类型是否属于预约类
    public static boolean isCureReserveOrder(String businessType) {
        for (BusinessTypeEnum bt : values()) {
            if (bt.getType().equals(businessType)) {
                return true;
            }
        }
        return false;
    }
}
