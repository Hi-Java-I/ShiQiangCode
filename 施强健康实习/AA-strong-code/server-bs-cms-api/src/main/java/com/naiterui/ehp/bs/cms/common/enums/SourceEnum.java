package com.naiterui.ehp.bs.cms.common.enums;

/**
 * 数据来源枚举类
 */
public enum SourceEnum {
    /**
     *
     */
    PATIENT_APP(0, "患者端APP"),
    DOCTOR_APP(1, "医生端app"),
    PATIENT_WECHAT(2, "患者微信"),
    PATIENT_ALIPAY(3, "患者支付宝"),
    ;

    private int code;
    private String msg;

    SourceEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param index
     * @return
     */
    public static SourceEnum getTitleEnumByCode(int index) {
        SourceEnum[] totalEnums = SourceEnum.class.getEnumConstants();
        for (SourceEnum sourceEnum : totalEnums) {
            if (sourceEnum.getCode() == index) {
                return sourceEnum;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
