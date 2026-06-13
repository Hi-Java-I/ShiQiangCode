package com.naiterui.ehp.bs.doctor.enums;

import io.swagger.models.auth.In;

import javax.print.attribute.IntegerSyntax;

public enum GroupTypeEnum {
    /**
     * 医患群
     */
    DOCTOR_TO_PATIENT(0),
//    int DOCTOR_TO_PATIENT = 0;
    /**
     * 医生团队群
     */
    DOCTOR_TO_DOCTOR(1),
//    int DOCTOR_TO_DOCTOR = 1;
    /**
     * 患者医助群
     */
    PATIENT_TO_DA(2),
//    int PATIENT_TO_DA = 2;

    /**
     * 导诊导医群
     */
    PATIENT_TO_PLATFORM(3),
//    int PATIENT_TO_PLATFORM = 3;

    /**
     * 医生私聊群
     */
    DOCTOR_TO_DA(4);
//    int DOCTOR_TO_DA = 4;

    private Integer type;
    GroupTypeEnum(Integer type){
        this.type=type;
    }
    public Integer getType(){
        return type;
    }
}
