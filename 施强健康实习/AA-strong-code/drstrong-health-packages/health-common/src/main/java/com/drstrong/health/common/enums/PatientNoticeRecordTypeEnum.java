package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;


@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PatientNoticeRecordTypeEnum {

    DOCTOR_ANNOUNCEMENT(1, "doctorAnnouncement", "医生发布公告"),
    DOCTOR_OUTPATIENT(2, "doctorOutpatient", "医生更新门诊时间"),
    DOCTOR_TEAM_TO_ACCEPT(3, "doctorTeamToAccept", "待医生团队接诊"),
    DOCTOR_TEAM_NONE_ACCEPT(4, "doctorTeamNoneAccept", "医生团队无人接诊"),
    ;

    private int value;
    private String name;
    private String desc;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    PatientNoticeRecordTypeEnum() {
    }

    PatientNoticeRecordTypeEnum(int value, String name, String desc) {
        this.value = value;
        this.name = name;
        this.desc = desc;
    }

    public static PatientNoticeRecordTypeEnum getPatientNoticeTypeByValue(int value) {
        for (PatientNoticeRecordTypeEnum patientNoticeType : PatientNoticeRecordTypeEnum.values()) {
            if (value == patientNoticeType.getValue()) {
                return patientNoticeType;
            }
        }
        return null;
    }

    public static PatientNoticeRecordTypeEnum getPatientNoticeTypeByName(String name) {
        for (PatientNoticeRecordTypeEnum patientNoticeType : PatientNoticeRecordTypeEnum.values()) {
            if (patientNoticeType.getName().equals(name)) {
                return patientNoticeType;
            }
        }
        return null;
    }
}
