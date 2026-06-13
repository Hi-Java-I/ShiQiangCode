package com.drstrong.health.common.enums;

public enum ProjectDataDeatilEnum {

    PATIENT_CNT(1, "患者人次", "患者人次"),
    INQUIRY_CNT(2, "问诊数", "问诊"),
    PRESCRIPTION_CNT(3, "处方数", "处方"),
    ORDER_CNT(4, "订单数", "订单");

    private final Integer code;
    private final String name;
    //周报描述
    private final String desc;

    ProjectDataDeatilEnum(Integer code, String name, String desc) {
        this.code = code;
        this.name = name;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public static String getNameByCode(Integer code) {
        for (ProjectDataDeatilEnum value : ProjectDataDeatilEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getName();
            }
        }
        return "";
    }

    public static Integer getCodeByName(String name) {
        for (ProjectDataDeatilEnum value : ProjectDataDeatilEnum.values()) {
            if (value.getName().equals(name)) {
                return value.getCode();
            }
        }
        return -1;
    }

    public static String getDescByCode(Integer code) {
        for (ProjectDataDeatilEnum value : ProjectDataDeatilEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return "";
    }

}
