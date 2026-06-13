package com.drstrong.health.assistant.enums;

/**
 * @Author qjf
 * @Date 2025/01/03/9:57
 */
public enum NewGroupTypeEnum {
    DOCTOR_PATIENT_GROUP(0),
    DOCTOR_TEAM_GROUP(1),
    PATIENT_PRIVATE_GROUP(2),//患者私聊
    PATIENT_MEDICAL_GUIDE_GROUP(3),//导诊
    DOCTOR_PRIVATE_GROUP(4);//医生私聊

    private Integer value;

    private NewGroupTypeEnum(Integer value) {
        this.value = value;
    }
    public Integer getValue() {
        return this.value;
    }
}
