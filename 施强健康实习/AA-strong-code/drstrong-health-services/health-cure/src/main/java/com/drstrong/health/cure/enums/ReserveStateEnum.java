package com.drstrong.health.cure.enums;

/**
 * 预约状态枚举
 */
public enum ReserveStateEnum {

    TO_BE_CONTACTED(0,"待确认"),
    CONTACTED(1,"已完成"),
    TO_CONSULT(3,"待就诊"),
    TO_PRESCRIBE(4,"待开方"),
    CANCELLED(2,"已取消"),
    MODIFY(5,"待患者确认"),// 待患者确认
    INVALID(6,"已失效"),
    EXPIRED(7,"已过期"),


    /*************预约挂号状态*******************/
    APPOINTMENT_SUCCESSFUL(8,"预约成功"),
    CANCEL_APPOINTMENT(9,"预约取消"),
    TAKEN_NUMBER(10,"已取号"),
    RETURNED_NUMBER(11,"已退号"),
    APPOINTMENT_EXPIRED(12,"过期失效"),
    ;

//    NEW_TO_CONFIRM_BY_DOCTOR(21,"待医生确认"),
//    NEW_TO_CONFIRM_BY_PATIENT(22,"待患者确认"),
//    NEW_TO_CONSULT(23,"待就诊"),
//    NEW_CONSULT(24,"已就诊"),
//    NEW_INVALID(25,"已失效"),
//    NEW_EXPIRED(29,"已过期");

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

    ReserveStateEnum() {
    }

    ReserveStateEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ReserveStateEnum getReserveStateEnum(int value) {
        for (ReserveStateEnum reserveState : ReserveStateEnum.values()) {
            if (value == reserveState.getValue()) {
                return reserveState;
            }
        }
        return null;
    }
}
