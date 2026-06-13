package com.drstrong.health.cure.enums;

/**
 * 问诊来源
 */
public enum ConsultSourceEnum {

    ONLINE_CONSULT(0,"在线问诊"),
    OFFLINE_RESERVE(1,"线下预约挂号"),
    DOCTOR_TEAM_CONSULT(2, "绑定项目医生团队-医生发起免费问诊"),
    PROJECT_BIND_CONSULT(3, "绑定项目医生-患者发起免费问诊"),
    /**
     * 医生主动续方，编码和dr_medication_recom表的recom_source字段保持一致
     */
    XUFANG_DOCTOR(6,"医生主动续方"),
    /**
     * 患者申请续方，编码和dr_medication_recom表的recom_source字段保持一致
     */
    XUFANG_PATIENT(7,"患者申请续方");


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

    ConsultSourceEnum() {
    }

    ConsultSourceEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
    public static PayServerPayStatusEnum getStatusById(Integer value) {
        for (PayServerPayStatusEnum payStatus : PayServerPayStatusEnum.values()) {
            if (payStatus.getValue() == value) {
                return payStatus;
            }
        }
        return null;
    }
}
