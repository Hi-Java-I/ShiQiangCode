package com.drstrong.health.cure.enums;

/**
 * 预约状态枚举
 */
public enum ReserveTagEnum {

    HIGH_LIGHT(1,"高亮"),
    PLACING_ASHES(2,"置灰"),
    ;

    private int value;
    private String desc;

    public int getValue() {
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

    ReserveTagEnum() {
    }

    ReserveTagEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ReserveTagEnum getReserveStateEnum(int value) {
        for (ReserveTagEnum reserveState : ReserveTagEnum.values()) {
            if (value == reserveState.getValue()) {
                return reserveState;
            }
        }
        return null;
    }
}
