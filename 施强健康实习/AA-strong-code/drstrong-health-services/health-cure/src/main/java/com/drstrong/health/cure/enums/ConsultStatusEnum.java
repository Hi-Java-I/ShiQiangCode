package com.drstrong.health.cure.enums;

/**
 * 问诊状态枚举
 */
public enum ConsultStatusEnum {

    TO_BE_CONSULTED(0,"待支付"),
    CONSULTING(1,"问诊中"),
    FINISHED(2,"已结束"),
    AUTO_CANCELED(3,"超时自动取消"),
    DOCTOR_CANCELED(4,"医生主动取消"),
    TO_ACCEPT(5,"待接诊");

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

    ConsultStatusEnum() {
    }

    ConsultStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
