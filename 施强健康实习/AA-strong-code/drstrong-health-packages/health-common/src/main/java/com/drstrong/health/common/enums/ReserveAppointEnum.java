package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预约挂号实现类枚举
 * @author wuheng
 */
@Getter
@AllArgsConstructor
public enum ReserveAppointEnum {
    /**
     * 金华医院
     */
    JH("JH"),

    ;
    /**
     * 医院标识
     */
    private String value;

    public static ReserveAppointEnum getReserveAppointEnum(String value) {
        for (ReserveAppointEnum reserveState : ReserveAppointEnum.values()) {
            if (value.equals(reserveState.getValue())) {
                return reserveState;
            }
        }
        return null;
    }

}
