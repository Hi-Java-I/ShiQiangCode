package com.naiterui.ehp.bs.cms.modules.oms.enums;

public enum CreatorTypeEnum {

    PATIENT(0,"患者"),
    DOCTOR(1,"医生"),
    ASSISTANT(2,"医助");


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

    CreatorTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static String getStatusById(Integer value) {
        for (CreatorTypeEnum payStatus : CreatorTypeEnum.values()) {
            if (value.equals(payStatus.getValue())) {
                return payStatus.getDesc();
            }
        }
        return null;
    }
}
