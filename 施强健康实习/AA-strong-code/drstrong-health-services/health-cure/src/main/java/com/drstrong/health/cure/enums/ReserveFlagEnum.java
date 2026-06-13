package com.drstrong.health.cure.enums;

import org.springframework.security.core.parameters.P;

import java.util.Arrays;
import java.util.Objects;

/**
 * 预约单是否一致
 */
public enum ReserveFlagEnum {

    NO(0,"不一致"),
    YES(1,"一致"),
    ;

    private Integer value;
    private String desc;

    public Integer getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    ReserveFlagEnum() {
    }

    ReserveFlagEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ReserveFlagEnum getReserveStateEnum(Integer value) {
        for (ReserveFlagEnum reserveState : ReserveFlagEnum.values()) {
            if (value.equals(reserveState.getValue())) {
                return reserveState;
            }
        }
        return null;
    }

}
