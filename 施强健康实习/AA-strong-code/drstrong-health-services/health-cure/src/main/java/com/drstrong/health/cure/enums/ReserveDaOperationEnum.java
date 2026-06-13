package com.drstrong.health.cure.enums;

/**
 * 预约状态枚举
 */
public enum ReserveDaOperationEnum {

    TO_BE_CONTACTED(0,"确认"),
    TO_UPDATE_CONTACTED(1,"修改");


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

    ReserveDaOperationEnum() {
    }

    ReserveDaOperationEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ReserveDaOperationEnum getReserveStateEnum(int value) {
        for (ReserveDaOperationEnum reserveState : ReserveDaOperationEnum.values()) {
            if (value == reserveState.getValue()) {
                return reserveState;
            }
        }
        return null;
    }
}
