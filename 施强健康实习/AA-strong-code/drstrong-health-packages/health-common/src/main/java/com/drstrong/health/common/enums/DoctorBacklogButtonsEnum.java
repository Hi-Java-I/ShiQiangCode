package com.drstrong.health.common.enums;

/**
 * 医生端-待办按钮枚举
 */
public enum DoctorBacklogButtonsEnum {
    //一键续方、调整处方、沟通患者、已开方、暂停用药
    ONE_KEY_RENEWAL(1, "一键续方"),
    ADJUST_PRESCRIPTION(2, "调整处方"),
    COMMUNICATE_PATIENT(3, "沟通患者"),
    OPEN_PRESCRIPTION(4, "已开方"),
    PAUSE_PRESCRIPTION(5, "暂停用药");

    private final Integer code;
    private final String value;

    DoctorBacklogButtonsEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static String getValueByCode(Integer code) {
        for (DoctorBacklogButtonsEnum value : DoctorBacklogButtonsEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }
}
