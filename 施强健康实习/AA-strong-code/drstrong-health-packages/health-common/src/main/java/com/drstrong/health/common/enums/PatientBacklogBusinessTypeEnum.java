package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;


@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PatientBacklogBusinessTypeEnum {

    PRESCRIPTION_UNPAID(1, "prescriptionUnpaid", "处方待支付"),
    XUFANG_REMIND(2, "xufangRemind", "续方提醒"),
    CURE_RESERVE(3, "cureReserve", "复诊预约"),
    CURE_REMIND(4, "cureRemind", "复诊提醒"),
    SUPPLEMENTARY_MEDICAL_RECORD(5, "supplementaryMedicalRecord", "补充诊疗记录"),
    EFFICACY_FOLLOWUP(6, "efficacyFollowup", "疗效跟踪"),
    EFFICACY_FEEDBACK(7, "efficacyFeedback", "疗效反馈"),
    SCALE_EVALUATION(8, "scaleEvaluation", "量表测评"),
    REAL_NAME_AUTHENTICATION(9, "realNameAuthentication", "实名认证");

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

    PatientBacklogBusinessTypeEnum() {
    }

    PatientBacklogBusinessTypeEnum(int value, String name, String desc) {
        this.value = value;
        this.name = name;
        this.desc = desc;
    }

    public static PatientBacklogBusinessTypeEnum getBacklogBusinessTypeByValue(int value) {
        for (PatientBacklogBusinessTypeEnum backlogBusinessType : PatientBacklogBusinessTypeEnum.values()) {
            if (value == backlogBusinessType.getValue()) {
                return backlogBusinessType;
            }
        }
        return null;
    }

    public static PatientBacklogBusinessTypeEnum getBacklogBusinessTypeByName(String name) {
        for (PatientBacklogBusinessTypeEnum backlogBusinessType : PatientBacklogBusinessTypeEnum.values()) {
            if (backlogBusinessType.getName().equals(name)) {
                return backlogBusinessType;
            }
        }
        return null;
    }
}
